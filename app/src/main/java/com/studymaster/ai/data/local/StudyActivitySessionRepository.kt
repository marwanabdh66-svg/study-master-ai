package com.studymaster.ai.data.local

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

/**
 * Device-local activity accounting only. It deliberately does not infer study time
 * from book page opens, task completion, app foreground time, or screen recomposition.
 */
class StudyActivitySessionRepository(
    private val dao: StudyActivitySessionDao,
    private val database: StudyMasterDatabase? = null
) {
    fun observe(policy: StudentExperiencePolicy): Flow<List<StudyActivitySessionEntity>> =
        if (!policy.isConfigured || !policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)) {
            flowOf(emptyList())
        } else dao.observeSessions(policy.studentScopeId, policy.contentScope.institutionId)

    suspend fun begin(
        policy: StudentExperiencePolicy,
        institutionId: String,
        subjectId: String,
        sourceType: String,
        sourceId: String,
        nowEpochMillis: Long
    ): String {
        require(policy.isConfigured && policy.ownsInstitutionScope(policy.studentScopeId, institutionId))
        require(institutionId.length <= 256)
        require(subjectId.isNotBlank() && subjectId.length <= 160)
        require(sourceType in StudyActivitySessionEntity.SOURCE_TYPES)
        require(sourceId.isNotBlank() && sourceId.length <= 512)
        require(nowEpochMillis >= 0L)
        val session = StudyActivitySessionEntity(
            sessionId = UUID.randomUUID().toString(),
            studentScopeId = policy.studentScopeId,
            institutionId = institutionId.trim(),
            subjectId = subjectId.trim(),
            sourceType = sourceType,
            sourceId = sourceId.trim(),
            startedAtEpochMillis = nowEpochMillis,
            updatedAtEpochMillis = nowEpochMillis
        )
        require(session.isValid())
        inTransaction { dao.insert(session) }
        return session.sessionId
    }

    /**
     * Cold-start recovery for one exact student/institution/source tuple.
     * Call only once during process initialization, before opening that source;
     * never call from a screen effect or while another tracker may be active.
     * Only ACTIVE rows become PAUSED. No time is inferred or added: the saved
     * duration remains the last committed monotonic checkpoint.
     */
    /**
     * Process-start recovery for every interrupted session belonging to the
     * currently selected student and institution. Invoke once before exposing
     * study screens or starting any live tracker. Only ACTIVE rows are paused;
     * no uncheckpointed duration is guessed or added.
     */
    suspend fun pauseInterruptedForStudent(
        policy: StudentExperiencePolicy,
        nowEpochMillis: Long
    ): Int {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId))
        require(policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        require(nowEpochMillis >= 0L)
        return inTransaction {
            dao.pauseActiveForStudent(
                studentScopeId = policy.studentScopeId,
                institutionId = policy.contentScope.institutionId,
                updatedAtEpochMillis = nowEpochMillis
            )
        }
    }

    suspend fun pauseInterruptedForSource(
        policy: StudentExperiencePolicy,
        sourceType: String,
        sourceId: String,
        nowEpochMillis: Long
    ): Int {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId))
        require(policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        require(sourceType in StudyActivitySessionEntity.SOURCE_TYPES)
        require(sourceId.isNotBlank() && sourceId.length <= 512)
        require(nowEpochMillis >= 0L)
        return inTransaction {
            dao.pauseActiveForSource(
                studentScopeId = policy.studentScopeId,
                institutionId = policy.contentScope.institutionId,
                sourceType = sourceType,
                sourceId = sourceId.trim(),
                updatedAtEpochMillis = nowEpochMillis
            )
        }
    }

    /**
     * Adds one explicitly measured active segment. Callers must checkpoint only
     * while the learner is actively engaged; each segment is capped at two minutes.
     * checkpointId rejects an immediate retry of the most recently stored checkpoint; callers should use a fresh unique identifier for every new segment.
     */
    suspend fun checkpoint(
        sessionId: String,
        policy: StudentExperiencePolicy,
        checkpointId: String,
        activeDurationMillis: Long,
        nowEpochMillis: Long
    ): Boolean {
        require(sessionId.isNotBlank() && checkpointId.isNotBlank())
        require(policy.isConfigured && policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        require(activeDurationMillis in 1L..MAX_CHECKPOINT_MILLIS)
        require(nowEpochMillis >= 0L)
        return inTransaction {
            dao.addCheckpoint(
                sessionId = sessionId,
                studentScopeId = policy.studentScopeId,
                institutionId = policy.contentScope.institutionId,
                checkpointId = checkpointId,
                durationDeltaMillis = activeDurationMillis,
                updatedAtEpochMillis = nowEpochMillis,
                maximumDurationMillis = StudyActivitySessionEntity.MAX_SESSION_DURATION_MILLIS
            ) > 0
        }
    }

    suspend fun pause(sessionId: String, policy: StudentExperiencePolicy, nowEpochMillis: Long): Boolean =
        transition(sessionId, policy, StudyActivitySessionEntity.STATUS_ACTIVE,
            StudyActivitySessionEntity.STATUS_PAUSED, nowEpochMillis, null)

    suspend fun resume(sessionId: String, policy: StudentExperiencePolicy, nowEpochMillis: Long): Boolean =
        transition(sessionId, policy, StudyActivitySessionEntity.STATUS_PAUSED,
            StudyActivitySessionEntity.STATUS_ACTIVE, nowEpochMillis, null)

    suspend fun complete(sessionId: String, policy: StudentExperiencePolicy, nowEpochMillis: Long): Boolean =
        transition(sessionId, policy, StudyActivitySessionEntity.STATUS_ACTIVE,
            StudyActivitySessionEntity.STATUS_COMPLETED, nowEpochMillis, nowEpochMillis)

    suspend fun abandon(sessionId: String, policy: StudentExperiencePolicy, nowEpochMillis: Long): Boolean {
        require(sessionId.isNotBlank() && policy.isConfigured &&
            policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) && nowEpochMillis >= 0L)
        val current = dao.find(sessionId, policy.studentScopeId, policy.contentScope.institutionId) ?: return false
        if (current.status !in setOf(
                StudyActivitySessionEntity.STATUS_ACTIVE,
                StudyActivitySessionEntity.STATUS_PAUSED
            )) return false
        return inTransaction {
            dao.transition(
                sessionId, policy.studentScopeId, policy.contentScope.institutionId, current.status,
                StudyActivitySessionEntity.STATUS_ABANDONED, nowEpochMillis, nowEpochMillis
            ) > 0
        }
    }

    private suspend fun transition(
        sessionId: String,
        policy: StudentExperiencePolicy,
        expected: String,
        next: String,
        nowEpochMillis: Long,
        endedAtEpochMillis: Long?
    ): Boolean {
        require(sessionId.isNotBlank() && policy.isConfigured &&
            policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) && nowEpochMillis >= 0L)
        return inTransaction {
            dao.transition(
                sessionId, policy.studentScopeId, policy.contentScope.institutionId, expected, next,
                nowEpochMillis, endedAtEpochMillis
            ) > 0
        }
    }

    private suspend fun <T> inTransaction(block: suspend () -> T): T {
        val db = database ?: return block()
        return db.withTransaction { block() }
    }

    companion object {
        const val MAX_CHECKPOINT_MILLIS = 2L * 60L * 1_000L
    }
}
