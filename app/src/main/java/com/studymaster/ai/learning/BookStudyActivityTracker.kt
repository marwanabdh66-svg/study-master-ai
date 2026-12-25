package com.studymaster.ai.learning

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.studymaster.ai.data.local.StudentExperiencePolicy
import com.studymaster.ai.data.local.StudyActivitySessionRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Tracks only recently interacted-with, foreground book sessions.
 * Monotonic elapsedRealtime measures segments; wall-clock timestamps are
 * metadata only and must never be used as proof of a weekly deadline.
 */
@Composable
fun rememberBookStudyInteraction(
    enabled: Boolean,
    policy: StudentExperiencePolicy?,
    repository: StudyActivitySessionRepository?,
    subjectId: String,
    bookId: String
): () -> Unit {
    val context = LocalContext.current
    val activity = context.findHostingActivity()
    val application = context.applicationContext as? Application
    val lastInteraction = remember(policy?.studentScopeId, subjectId, bookId) { mutableLongStateOf(0L) }
    var resumed by remember(activity) { mutableStateOf(
        (activity as? LifecycleOwner)?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true
    ) }
    var sessionId by remember(policy?.studentScopeId, subjectId, bookId) { mutableStateOf<String?>(null) }
    var sessionPaused by remember(policy?.studentScopeId, subjectId, bookId) { mutableStateOf(false) }

    DisposableEffect(application, activity) {
        if (application == null || activity == null) {
            resumed = false
            onDispose { }
        } else {
            val callbacks = object : Application.ActivityLifecycleCallbacks {
                override fun onActivityResumed(candidate: Activity) {
                    if (candidate === activity) resumed = true
                }
                override fun onActivityPaused(candidate: Activity) {
                    if (candidate === activity) {
                        // A touch from before backgrounding must never restart a
                        // study session automatically when the Activity resumes.
                        lastInteraction.longValue = 0L
                        resumed = false
                    }
                }
                override fun onActivityCreated(candidate: Activity, state: Bundle?) = Unit
                override fun onActivityStarted(candidate: Activity) = Unit
                override fun onActivitySaveInstanceState(candidate: Activity, state: Bundle) = Unit
                override fun onActivityStopped(candidate: Activity) = Unit
                override fun onActivityDestroyed(candidate: Activity) = Unit
            }
            application.registerActivityLifecycleCallbacks(callbacks)
            onDispose {
                application.unregisterActivityLifecycleCallbacks(callbacks)
                lastInteraction.longValue = 0L
                resumed = false
            }
        }
    }

    LaunchedEffect(enabled, resumed, policy?.studentScopeId, subjectId, bookId) {
        val activePolicy = policy ?: return@LaunchedEffect
        val activeRepository = repository ?: return@LaunchedEffect
        if (!enabled || !resumed || !activePolicy.isConfigured ||
            !activePolicy.ownsInstitutionScope(activePolicy.studentScopeId, activePolicy.contentScope.institutionId) ||
            subjectId.isBlank() || bookId.isBlank()
        ) return@LaunchedEffect

        var lastCheckpointElapsed = SystemClock.elapsedRealtime()
        suspend fun pauseAndFlush(activeId: String) {
            val nowElapsed = SystemClock.elapsedRealtime()
            val finalDelta = nowElapsed - lastCheckpointElapsed
            try {
                if (finalDelta in 1L..StudyActivitySessionRepository.MAX_CHECKPOINT_MILLIS) {
                    activeRepository.checkpoint(
                        sessionId = activeId,
                        policy = activePolicy,
                        checkpointId = UUID.randomUUID().toString(),
                        activeDurationMillis = finalDelta,
                        nowEpochMillis = System.currentTimeMillis().coerceAtLeast(0L)
                    )
                }
            } finally {
                activeRepository.pause(
                    activeId,
                    activePolicy,
                    System.currentTimeMillis().coerceAtLeast(0L)
                )
                sessionPaused = true
            }
        }
        try {
            while (isActive) {
                delay(CHECKPOINT_INTERVAL_MILLIS)
                val nowElapsed = SystemClock.elapsedRealtime()
                val interactionElapsed = lastInteraction.longValue
                val activelyEngaged = interactionElapsed > 0L &&
                    nowElapsed >= interactionElapsed &&
                    nowElapsed - interactionElapsed <= IDLE_TIMEOUT_MILLIS

                if (!activelyEngaged) {
                    val activeId = sessionId
                    if (activeId != null && !sessionPaused) {
                        pauseAndFlush(activeId)
                    }
                    continue
                }

                var activeId = sessionId
                if (activeId == null) {
                    activeId = activeRepository.begin(
                        policy = activePolicy,
                        institutionId = activePolicy.contentScope.institutionId,
                        subjectId = subjectId,
                        sourceType = "BOOK_LESSON",
                        sourceId = bookId,
                        nowEpochMillis = System.currentTimeMillis().coerceAtLeast(0L)
                    )
                    sessionId = activeId
                    sessionPaused = false
                    lastCheckpointElapsed = nowElapsed
                    continue
                }

                if (sessionPaused) {
                    activeRepository.resume(activeId, activePolicy, System.currentTimeMillis().coerceAtLeast(0L))
                    sessionPaused = false
                    lastCheckpointElapsed = nowElapsed
                    continue
                }

                val elapsedDelta = nowElapsed - lastCheckpointElapsed
                if (elapsedDelta in 1L..StudyActivitySessionRepository.MAX_CHECKPOINT_MILLIS) {
                    activeRepository.checkpoint(
                        sessionId = activeId,
                        policy = activePolicy,
                        checkpointId = UUID.randomUUID().toString(),
                        activeDurationMillis = elapsedDelta,
                        nowEpochMillis = System.currentTimeMillis().coerceAtLeast(0L)
                    )
                }
                lastCheckpointElapsed = nowElapsed
            }
        } finally {
            val activeId = sessionId
            if (activeId != null && !sessionPaused) {
                withContext(NonCancellable) {
                    pauseAndFlush(activeId)
                }
            }
        }
    }

    return remember(policy?.studentScopeId, subjectId, bookId) {
        {
            val now = SystemClock.elapsedRealtime().coerceAtLeast(1L)
            if (now - lastInteraction.longValue >= INTERACTION_THROTTLE_MILLIS) {
                lastInteraction.longValue = now
            }
        }
    }
}

private const val INTERACTION_THROTTLE_MILLIS = 5_000L
private const val CHECKPOINT_INTERVAL_MILLIS = 15_000L
private const val IDLE_TIMEOUT_MILLIS = 60_000L

private fun Context.findHostingActivity(): Activity? {
    var current: Context = this
    val visited = mutableSetOf<Context>()
    while (visited.add(current)) {
        when (current) {
            is Activity -> return current
            is ContextWrapper -> current = current.baseContext
            else -> return null
        }
    }
    return null
}
