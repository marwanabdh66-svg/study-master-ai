package com.studymaster.ai.data.sync

enum class SyncDecision {
    UPLOAD_LOCAL,
    DOWNLOAD_REMOTE,
    ALREADY_SYNCHRONIZED,
    MANUAL_CONFLICT_REVIEW,
    APPLY_REMOTE_DELETE,
    KEEP_LOCAL_DELETE
}

data class SyncVersion(
    val entityId: String,
    val localVersion: Long,
    val remoteVersion: Long?,
    val localUpdatedAtEpochMillis: Long,
    val remoteUpdatedAtEpochMillis: Long?,
    val lastSyncedAtEpochMillis: Long?,
    val localDeleted: Boolean = false,
    val remoteDeleted: Boolean = false
)

object SyncConflictResolver {
    /**
     * Avoids silent last-write-wins data loss. If both sides changed since the
     * last successful sync, require explicit conflict review.
     */
    fun decide(version: SyncVersion): SyncDecision {
        require(version.entityId.isNotBlank())
        require(version.localVersion >= 0 && version.localUpdatedAtEpochMillis >= 0)
        require(version.remoteVersion == null || version.remoteVersion >= 0)
        require(version.remoteUpdatedAtEpochMillis == null || version.remoteUpdatedAtEpochMillis >= 0)
        require(version.lastSyncedAtEpochMillis == null || version.lastSyncedAtEpochMillis >= 0)

        if (version.remoteVersion == null || version.remoteUpdatedAtEpochMillis == null) {
            return if (version.localDeleted) SyncDecision.KEEP_LOCAL_DELETE else SyncDecision.UPLOAD_LOCAL
        }
        if (version.localDeleted && version.remoteDeleted) return SyncDecision.ALREADY_SYNCHRONIZED

        val lastSync = version.lastSyncedAtEpochMillis
        val localChanged = lastSync == null || version.localUpdatedAtEpochMillis > lastSync
        val remoteChanged = lastSync == null || version.remoteUpdatedAtEpochMillis > lastSync

        if (localChanged && remoteChanged) return SyncDecision.MANUAL_CONFLICT_REVIEW
        if (version.remoteDeleted && localChanged) return SyncDecision.MANUAL_CONFLICT_REVIEW
        if (version.localDeleted && remoteChanged) return SyncDecision.MANUAL_CONFLICT_REVIEW
        if (version.remoteDeleted) return SyncDecision.APPLY_REMOTE_DELETE
        if (version.localDeleted) return SyncDecision.KEEP_LOCAL_DELETE
        if (localChanged) return SyncDecision.UPLOAD_LOCAL
        if (remoteChanged) return SyncDecision.DOWNLOAD_REMOTE
        return SyncDecision.ALREADY_SYNCHRONIZED
    }
}
