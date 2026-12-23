package com.studymaster.ai.data.local

/**
 * Offline-first synchronization contract.
 *
 * The current application intentionally runs in LOCAL_ONLY mode until a trusted
 * backend and authenticated student identity are configured. This model prevents
 * UI and repositories from treating a local save as a successful cloud sync.
 */
enum class StudentSyncMode {
    LOCAL_ONLY,
    REMOTE_CONFIGURED
}

enum class StudentSyncStatus {
    LOCAL_SAVED,
    WAITING_FOR_BACKEND,
    SYNCED,
    CONFLICT,
    FAILED
}

data class StudentSyncSnapshot(
    val studentScopeId: String,
    val localRevision: Long,
    val remoteRevision: Long? = null,
    val mode: StudentSyncMode = StudentSyncMode.LOCAL_ONLY,
    val status: StudentSyncStatus = StudentSyncStatus.LOCAL_SAVED,
    val remoteStudentScopeId: String? = null
)

sealed interface StudentSyncDecision {
    data object KeepLocalOnly : StudentSyncDecision
    data object UploadLocal : StudentSyncDecision
    data object DownloadRemote : StudentSyncDecision
    data object ResolveConflict : StudentSyncDecision
    data class Reject(val reason: String) : StudentSyncDecision
}

/**
 * Computes a safe next step without performing network I/O.
 * Student scopes must match before revisions are compared.
 */
object StudentSyncPolicy {
    fun decide(snapshot: StudentSyncSnapshot): StudentSyncDecision {
        if (snapshot.studentScopeId.isBlank()) {
            return StudentSyncDecision.Reject("معرف ملف الطالب غير صالح")
        }
        if (snapshot.localRevision < 0L || (snapshot.remoteRevision != null && snapshot.remoteRevision < 0L)) {
            return StudentSyncDecision.Reject("رقم إصدار المزامنة غير صالح")
        }
        if (snapshot.mode == StudentSyncMode.LOCAL_ONLY) {
            return StudentSyncDecision.KeepLocalOnly
        }
        if (snapshot.remoteStudentScopeId != null && snapshot.remoteStudentScopeId != snapshot.studentScopeId) {
            return StudentSyncDecision.Reject("نطاق بيانات المزامنة لا يطابق الطالب")
        }
        if (snapshot.remoteRevision != null && snapshot.remoteStudentScopeId == null) {
            return StudentSyncDecision.Reject("تعذر التحقق من نطاق البيانات البعيدة")
        }

        val remote = snapshot.remoteRevision
            ?: return StudentSyncDecision.UploadLocal

        return when {
            snapshot.localRevision > remote -> StudentSyncDecision.UploadLocal
            snapshot.localRevision < remote -> StudentSyncDecision.DownloadRemote
            else -> StudentSyncDecision.ResolveConflict
        }
    }

    fun visibleStatus(mode: StudentSyncMode, status: StudentSyncStatus): StudentSyncStatus =
        if (mode == StudentSyncMode.LOCAL_ONLY && status == StudentSyncStatus.SYNCED) {
            StudentSyncStatus.WAITING_FOR_BACKEND
        } else {
            status
        }
}
