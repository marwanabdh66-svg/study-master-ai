package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Per-student local sync cursor. This is local bookkeeping, not proof of a
 * remote account or a successful cloud transfer.
 */
@Entity(tableName = "student_sync_state")
data class StudentSyncStateEntity(
    @PrimaryKey val studentScopeId: String,
    @ColumnInfo(defaultValue = "0") val localRevision: Long = 0L,
    val remoteRevision: Long? = null,
    val lastSyncedRevision: Long? = null,
    @ColumnInfo(defaultValue = "'LOCAL_SAVED'") val status: String = "LOCAL_SAVED",
    val updatedAtEpochMillis: Long
)

/**
 * Metadata-only outbox. Learning content and private answers are deliberately
 * not copied into this table; a future authenticated backend must define a
 * separately reviewed, encrypted payload contract.
 */
@Entity(
    tableName = "student_sync_changes",
    indices = [
        Index(value = ["studentScopeId", "revision"], unique = true),
        Index(value = ["studentScopeId", "deliveryState", "createdAtEpochMillis"])
    ]
)
data class StudentSyncChangeEntity(
    @PrimaryKey val changeId: String,
    val studentScopeId: String,
    val revision: Long,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val payloadDigest: String?,
    val createdAtEpochMillis: Long,
    @ColumnInfo(defaultValue = "'PENDING'") val deliveryState: String = "PENDING",
    @ColumnInfo(defaultValue = "0") val retryCount: Int = 0,
    val lastErrorCode: String? = null
)

object StudentSyncLedgerValidator {
    private val digestPattern = Regex("^[a-fA-F0-9]{64}$")
    private val safeTokenPattern = Regex("^[A-Za-z0-9_.:-]{1,120}$")
    private val supportedEntityTypes = setOf("study_task", "quiz_attempt", "review_card")
    private val deliveryStates = setOf("PENDING", "UPLOADING", "FAILED", "CONFLICT")

    fun validateDelivery(state: String, retryCount: Int): String? = when {
        state !in deliveryStates -> "حالة المزامنة غير صالحة"
        retryCount < 0 -> "عدد المحاولات غير صالح"
        else -> null
    }

    fun validate(change: StudentSyncChangeEntity): String? = when {
        change.changeId.isBlank() -> "معرف التغيير مطلوب"
        change.studentScopeId.isBlank() -> "نطاق الطالب مطلوب"
        change.revision <= 0L -> "إصدار التغيير غير صالح"
        !safeTokenPattern.matches(change.entityType) -> "نوع السجل غير صالح"
        change.entityType !in supportedEntityTypes -> "نوع السجل غير مدعوم"
        !safeTokenPattern.matches(change.entityId) -> "معرف السجل غير صالح"
        change.operation !in setOf("UPSERT", "DELETE") -> "نوع العملية غير مدعوم"
        change.payloadDigest != null && !digestPattern.matches(change.payloadDigest) ->
            "بصمة المحتوى غير صالحة"
        change.createdAtEpochMillis <= 0L -> "وقت التغيير غير صالح"
        validateDelivery(change.deliveryState, change.retryCount) != null ->
            validateDelivery(change.deliveryState, change.retryCount)
        else -> null
    }
}

object StudentSyncRevision {
    fun next(localRevision: Long, latestRecordedRevision: Long): Long {
        require(localRevision >= 0L && latestRecordedRevision >= 0L)
        val highest = maxOf(localRevision, latestRecordedRevision)
        require(highest < Long.MAX_VALUE) { "Local revision overflow" }
        return highest + 1L
    }
}

object StudentSyncDeliveryTransitions {
    private val transitions = mapOf(
        "PENDING" to setOf("UPLOADING", "FAILED", "CONFLICT"),
        "UPLOADING" to setOf("PENDING", "FAILED", "CONFLICT"),
        "FAILED" to setOf("PENDING", "UPLOADING", "CONFLICT"),
        "CONFLICT" to setOf("PENDING")
    )

    fun allows(from: String, to: String): Boolean =
        to != "SYNCED" && transitions[from]?.contains(to) == true
}
