package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentSyncDao {
    @Query("SELECT * FROM student_sync_state WHERE studentScopeId = :studentScopeId LIMIT 1")
    suspend fun getState(studentScopeId: String): StudentSyncStateEntity?

    @Query("SELECT * FROM student_sync_state WHERE studentScopeId = :studentScopeId LIMIT 1")
    fun observeState(studentScopeId: String): Flow<StudentSyncStateEntity?>

    @Query("SELECT * FROM student_sync_changes WHERE studentScopeId = :studentScopeId ORDER BY revision DESC")
    fun observeChanges(studentScopeId: String): Flow<List<StudentSyncChangeEntity>>

    @Query("SELECT COALESCE(MAX(revision), 0) FROM student_sync_changes WHERE studentScopeId = :studentScopeId")
    suspend fun latestRecordedRevision(studentScopeId: String): Long

    @Query("SELECT * FROM student_sync_changes WHERE studentScopeId = :studentScopeId AND deliveryState = 'PENDING' ORDER BY revision ASC LIMIT :limit")
    suspend fun pendingChanges(studentScopeId: String, limit: Int = 100): List<StudentSyncChangeEntity>

    @Query("SELECT * FROM student_sync_changes WHERE studentScopeId = :studentScopeId AND changeId = :changeId LIMIT 1")
    suspend fun getChange(studentScopeId: String, changeId: String): StudentSyncChangeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putState(state: StudentSyncStateEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertChange(change: StudentSyncChangeEntity)

    /**
     * Advances one student's local revision and writes its outbox entry in the
     * same Room transaction, so a crash cannot leave one without the other.
     * The outbox maximum is used as a recovery cursor if state metadata is lost.
     */
    @Transaction
    suspend fun appendLocalChange(change: StudentSyncChangeEntity): Long {
        val validationError = StudentSyncLedgerValidator.validate(change)
        require(validationError == null) { validationError ?: "Invalid sync change" }
        val current = getState(change.studentScopeId)
        val latestRecorded = latestRecordedRevision(change.studentScopeId)
        val nextRevision = StudentSyncRevision.next(current?.localRevision ?: 0L, latestRecorded)
        val stampedChange = change.copy(revision = nextRevision, deliveryState = "PENDING")
        putState(
            StudentSyncStateEntity(
                studentScopeId = change.studentScopeId,
                localRevision = nextRevision,
                remoteRevision = current?.remoteRevision,
                lastSyncedRevision = current?.lastSyncedRevision,
                status = "LOCAL_SAVED",
                updatedAtEpochMillis = change.createdAtEpochMillis
            )
        )
        insertChange(stampedChange)
        return nextRevision
    }

    @Query("UPDATE student_sync_changes SET deliveryState = :state, retryCount = :retryCount, lastErrorCode = :errorCode WHERE studentScopeId = :studentScopeId AND changeId = :changeId AND deliveryState = :expectedState")
    suspend fun updateChangeDeliveryInternal(
        studentScopeId: String,
        changeId: String,
        expectedState: String,
        state: String,
        retryCount: Int,
        errorCode: String?
    ): Int

    suspend fun updateChangeDelivery(
        studentScopeId: String,
        changeId: String,
        state: String,
        retryCount: Int,
        errorCode: String? = null
    ): Int {
        require(studentScopeId.isNotBlank() && changeId.isNotBlank())
        val validationError = StudentSyncLedgerValidator.validateDelivery(state, retryCount)
        require(validationError == null) { validationError ?: "Invalid delivery state" }
        val current = getChange(studentScopeId, changeId) ?: return 0
        require(StudentSyncDeliveryTransitions.allows(current.deliveryState, state)) {
            "Illegal sync delivery transition"
        }
        require(retryCount >= current.retryCount) {
            "Sync retry count cannot move backwards"
        }
        return updateChangeDeliveryInternal(studentScopeId, changeId, current.deliveryState, state, retryCount, errorCode)
    }

    @Query("UPDATE student_sync_changes SET deliveryState = 'UPLOADING' WHERE studentScopeId = :studentScopeId AND revision <= :throughRevision AND deliveryState = 'PENDING'")
    suspend fun markPendingAsUploading(studentScopeId: String, throughRevision: Long): Int

    @Query("UPDATE student_sync_changes SET deliveryState = 'SYNCED', lastErrorCode = NULL WHERE studentScopeId = :studentScopeId AND revision <= :throughRevision AND deliveryState = 'UPLOADING'")
    suspend fun markUploadingAsSynced(studentScopeId: String, throughRevision: Long): Int

    @Query("SELECT COUNT(*) FROM student_sync_changes WHERE studentScopeId = :studentScopeId AND revision > :afterRevision AND revision <= :throughRevision AND deliveryState NOT IN ('UPLOADING', 'SYNCED')")
    suspend fun countUnreadyChanges(studentScopeId: String, afterRevision: Long, throughRevision: Long): Int

    /**
     * May be called only after a backend has acknowledged the exact student
     * scope and revision. No network call is performed by this DAO.
     */
    @Transaction
    suspend fun acknowledgeRemoteBatch(
        studentScopeId: String,
        remoteStudentScopeId: String,
        throughRevision: Long,
        remoteRevision: Long,
        acknowledgedAtEpochMillis: Long
    ): Int {
        require(studentScopeId.isNotBlank())
        require(remoteStudentScopeId == studentScopeId)
        require(throughRevision > 0L && remoteRevision >= throughRevision)
        require(acknowledgedAtEpochMillis > 0L)
        val current = getState(studentScopeId) ?: return 0
        require(throughRevision <= current.localRevision)
        require(remoteRevision >= (current.remoteRevision ?: 0L))
        require(countUnreadyChanges(studentScopeId, current.lastSyncedRevision ?: 0L, throughRevision) == 0) {
            "Cannot acknowledge a batch with unready changes"
        }
        val acknowledged = markUploadingAsSynced(studentScopeId, throughRevision)
        if (acknowledged > 0) {
            putState(
                current.copy(
                    remoteRevision = maxOf(current.remoteRevision ?: 0L, remoteRevision),
                    lastSyncedRevision = maxOf(current.lastSyncedRevision ?: 0L, throughRevision),
                    status = when {
                        remoteRevision > throughRevision -> "CONFLICT"
                        throughRevision >= current.localRevision -> "SYNCED"
                        else -> "LOCAL_SAVED"
                    },
                    updatedAtEpochMillis = acknowledgedAtEpochMillis
                )
            )
        }
        return acknowledged
    }

    @Query("DELETE FROM student_sync_changes WHERE studentScopeId = :studentScopeId AND revision <= :throughRevision AND deliveryState = 'SYNCED' AND revision < (SELECT MAX(revision) FROM student_sync_changes WHERE studentScopeId = :studentScopeId)")
    suspend fun pruneSyncedChanges(studentScopeId: String, throughRevision: Long): Int

    @Query("SELECT COUNT(*) FROM student_sync_changes WHERE studentScopeId = :studentScopeId AND deliveryState IN ('PENDING', 'UPLOADING', 'FAILED', 'CONFLICT')")
    fun observeOutstandingCount(studentScopeId: String): Flow<Int>
}
