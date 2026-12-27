package com.studymaster.ai.learning

import android.Manifest
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import com.studymaster.ai.data.local.StudentPreferences
import androidx.work.workDataOf
import com.studymaster.ai.MainActivity
import java.util.concurrent.TimeUnit
import androidx.compose.ui.unit.dp

object StudyReminderScheduler {
    private const val PREFS = "study_reminder_settings"
    private const val UNIQUE_WORK = "study_master_daily_reminder"
    private const val NOTIFICATION_ID = 7314
    internal const val INPUT_STUDENT_ID = "student_id"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("enabled", false)

    fun hour(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("hour", 18).coerceIn(0, 23)

    fun minute(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("minute", 0).coerceIn(0, 59)

    fun configure(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        require(hour in 0..23 && minute in 0..59)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", enabled)
            .putInt("hour", hour)
            .putInt("minute", minute)
            .apply()
        if (enabled) {
            CoroutineScope(Dispatchers.IO).launch { scheduleNext(context) }
        } else {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }

    /** Rebinds the reminder to the newly active student without carrying work across profiles. */
    fun onStudentProfileChanged(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
        CoroutineScope(Dispatchers.IO).launch {
            val activeStudentId = StudentPreferences(context).profile.first().studentId
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val previousStudentId = prefs.getString("last_active_notification_student", null)
            if (previousStudentId != null && previousStudentId != activeStudentId) {
                NotificationManagerCompat.from(context).cancelAll()
            }
            prefs.edit().putString("last_active_notification_student", activeStudentId).apply()

            val globallyEnabled = StudentPreferences(context).notificationsEnabled.first()
            if (!globallyEnabled) {
                NotificationManagerCompat.from(context).cancelAll()
            } else if (isEnabled(context)) {
                scheduleNext(context)
            }
        }
    }

    fun onGlobalNotificationsChanged(context: Context, enabled: Boolean) {
        if (!enabled) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
            NotificationManagerCompat.from(context).cancelAll()
        } else {
            AppNotificationController.ensureChannels(context)
            if (isEnabled(context)) {
                CoroutineScope(Dispatchers.IO).launch { scheduleNext(context) }
            }
        }
    }

    internal suspend fun scheduleNext(
        context: Context,
        appendAfterCurrent: Boolean = false,
        expectedStudentId: String? = null
    ) {
        if (!isEnabled(context)) return
        val preferences = StudentPreferences(context)
        if (!preferences.notificationsEnabled.first() || !AppNotificationController.hasSystemPermission(context)) return
        val activeStudentId = preferences.profile.first().studentId
        if (activeStudentId.isBlank() || (expectedStudentId != null && activeStudentId != expectedStudentId)) return

        val nowMillis = System.currentTimeMillis()
        val nextAtMillis = StudyReminderTimePolicy.nextTriggerAtMillis(
            nowMillis = nowMillis,
            hour = hour(context),
            minute = minute(context)
        )
        val delay = (nextAtMillis - nowMillis).coerceAtLeast(1_000L)
        val request = OneTimeWorkRequestBuilder<StudyReminderWorker>()
            .setInputData(workDataOf(INPUT_STUDENT_ID to activeStudentId))
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        val policy = if (appendAfterCurrent) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE
        WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_WORK, policy, request)
    }

    internal suspend fun showReminder(context: Context, studentId: String) {
        if (!AppNotificationController.canPost(context, studentId)) return
        AppNotificationController.ensureChannels(context)
        val openApp = PendingIntent.getActivity(
            context, 7314, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, AppNotificationController.CHANNEL_STUDY)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("حان وقت خطوتك الجميلة")
            .setContentText("ابدأ بعشر دقائق فقط؛ المثابرة تصنع فرقاً كبيراً مع الأيام.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("لا تحتاج إلى إنجاز كل شيء دفعة واحدة. ابدأ بعشر دقائق من التركيز، وخذ استراحة قصيرة، ثم واصل. كل يوم تتقدم فيه هو خطوة نحو حلمك."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openApp)
        AppNotificationController.post(context, studentId, NOTIFICATION_ID, AppNotificationController.CHANNEL_STUDY, notification)
    }
}

class StudyReminderWorker(context: Context, parameters: WorkerParameters) : Worker(context, parameters) {
    override fun doWork(): Result {
        if (!StudyReminderScheduler.isEnabled(applicationContext)) return Result.success()
        val studentId = inputData.getString(StudyReminderScheduler.INPUT_STUDENT_ID)
            ?: return Result.success()
        return try {
            runBlocking {
                if (!AppNotificationController.canPost(applicationContext, studentId)) {
                    return@runBlocking
                }
                StudyReminderScheduler.showReminder(applicationContext, studentId)
                StudyReminderScheduler.scheduleNext(
                    applicationContext,
                    appendAfterCurrent = true,
                    expectedStudentId = studentId
                )
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

@androidx.compose.runtime.Composable
fun StudyReminderCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var enabled by androidx.compose.runtime.remember(context) {
        androidx.compose.runtime.mutableStateOf(StudyReminderScheduler.isEnabled(context))
    }
    var hour by androidx.compose.runtime.remember(context) {
        androidx.compose.runtime.mutableIntStateOf(StudyReminderScheduler.hour(context))
    }
    var minute by androidx.compose.runtime.remember(context) {
        androidx.compose.runtime.mutableIntStateOf(StudyReminderScheduler.minute(context))
    }
    var status by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enabled = true
            StudyReminderScheduler.configure(context, true, hour, minute)
            status = "تم تفعيل التذكير اليومي."
        } else {
            status = "لم يتم منح إذن الإشعارات؛ يمكنك تفعيله من إعدادات الهاتف."
        }
    }

    androidx.compose.material3.Card(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        shape = androidx.compose.material3.MaterialTheme.shapes.large,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(11.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = androidx.compose.material3.MaterialTheme.shapes.medium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(
                        Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                        modifier = androidx.compose.ui.Modifier.padding(9.dp).size(23.dp)
                    )
                }
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier.weight(1f),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
                ) {
                    androidx.compose.material3.Text(
                        "تذكيرك اليومي بالمذاكرة",
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                    )
                    androidx.compose.material3.Text(
                        "رسالة تشجيعية يومية في الوقت الذي تختاره.",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
                androidx.compose.material3.Switch(
                    checked = enabled,
                    onCheckedChange = { checked ->
                        if (!checked) {
                            enabled = false
                            StudyReminderScheduler.configure(context, false, hour, minute)
                            status = "تم إيقاف التذكيرات."
                        } else if (Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            enabled = true
                            StudyReminderScheduler.configure(context, true, hour, minute)
                            status = "تم تفعيل التذكير اليومي."
                        }
                    }
                )
            }
            androidx.compose.material3.Surface(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                shape = androidx.compose.material3.MaterialTheme.shapes.medium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
            ) {
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)) {
                        androidx.compose.material3.Text(
                            "موعد التذكير اليومي",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            style = androidx.compose.material3.MaterialTheme.typography.labelMedium
                        )
                        androidx.compose.material3.Text(
                            "%02d:%02d".format(hour, minute),
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                        )
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            TimePickerDialog(context, { _, selectedHour, selectedMinute ->
                                hour = selectedHour
                                minute = selectedMinute
                                StudyReminderScheduler.configure(context, enabled, hour, minute)
                                status = "وقت التذكير: %02d:%02d".format(hour, minute)
                            }, hour, minute, true).show()
                        }
                    ) {
                        androidx.compose.material3.Text("تغيير الوقت")
                    }
                }
            }
            if (status.isNotBlank()) {
                androidx.compose.material3.Text(
                    status,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
            }
            androidx.compose.material3.Text(
                "قد يتغير وقت وصول الإشعار قليلاً حسب إعدادات توفير الطاقة في الهاتف.",
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall
            )
        }
    }
}
