package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local, provisional record of an explicitly started study session.
 * A book being opened or a Compose screen being recomposed never creates a session.
 * Device timestamps and durations are user-device data, not proof for weekly gating.
 */
@Entity(
    tableName = "study_activity_sessions",
    indices = [
        Index(value = ["studentScopeId", "institutionId", "startedAtEpochMillis"]),
        Index(value = ["studentScopeId", "institutionId", "status"]),
        Index(value = ["studentScopeId", "institutionId", "subjectId", "startedAtEpochMillis"])
    ]
)
data class StudyActivitySessionEntity(
    @PrimaryKey val sessionId: String,
    val studentScopeId: String,
    val institutionId: String,
    val subjectId: String,
    val sourceType: String,
    val sourceId: String,
    val startedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val durationMillis: Long = 0L,
    val status: String = STATUS_ACTIVE,
    val endedAtEpochMillis: Long? = null,
    val lastCheckpointId: String? = null
) {
    fun isValid(): Boolean =
        sessionId.isNotBlank() && sessionId.length <= 160 &&
            studentScopeId.isNotBlank() && studentScopeId.length <= 2_048 &&
            institutionId.isNotBlank() && institutionId.length <= 256 &&
            subjectId.isNotBlank() && subjectId.length <= 160 &&
            sourceType in SOURCE_TYPES && sourceId.isNotBlank() && sourceId.length <= 512 &&
            startedAtEpochMillis >= 0L && updatedAtEpochMillis >= 0L &&
            durationMillis in 0L..MAX_SESSION_DURATION_MILLIS &&
            status in STATUSES &&
            (endedAtEpochMillis == null || endedAtEpochMillis >= 0L) &&
            (lastCheckpointId == null || lastCheckpointId.isNotBlank())

    companion object {
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_PAUSED = "PAUSED"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_ABANDONED = "ABANDONED"
        const val MAX_SESSION_DURATION_MILLIS = 12L * 60L * 60L * 1_000L
        val STATUSES = setOf(STATUS_ACTIVE, STATUS_PAUSED, STATUS_COMPLETED, STATUS_ABANDONED)
        val SOURCE_TYPES = setOf("BOOK_LESSON", "PRACTICE", "LAB", "REVIEW", "OTHER")
    }
}
