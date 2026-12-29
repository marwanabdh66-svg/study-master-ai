package com.studymaster.ai

/**
 * UI-only state contracts. Data and repositories can implement these contracts later;
 * screens must not claim network or storage operations succeeded without real results.
 */
sealed interface ScreenUiState<out T> {
    data object Loading : ScreenUiState<Nothing>
    data object Empty : ScreenUiState<Nothing>
    data object OfflineLimited : ScreenUiState<Nothing>
    data class Error(val userMessage: String, val suggestedAction: String) : ScreenUiState<Nothing>
    data class Ready<T>(val data: T) : ScreenUiState<T>
}

sealed interface BookDownloadState {
    data object NotDownloaded : BookDownloadState
    data object Queued : BookDownloadState
    data class Downloading(val progress: Int, val parallelSlot: Int) : BookDownloadState
    data object Paused : BookDownloadState
    data class Failed(val reason: String) : BookDownloadState
    data class InsufficientStorage(val requiredBytes: Long, val availableBytes: Long) : BookDownloadState
    data object Repairing : BookDownloadState
    data class UpdateAvailable(val versionLabel: String) : BookDownloadState
    data class Downloaded(val versionLabel: String) : BookDownloadState
}

sealed interface AiTutorUiState {
    data object ScopeSelection : AiTutorUiState
    data object OfflineBlocked : AiTutorUiState
    data object RecordingVoice : AiTutorUiState
    data object CapturingBookCrop : AiTutorUiState
    data object StreamingAnswer : AiTutorUiState
    data object HistoryCleared : AiTutorUiState
    data object Ready : AiTutorUiState
}

sealed interface AssignmentWorkflowState {
    data object Assigned : AssignmentWorkflowState
    data object Draft : AssignmentWorkflowState
    data object Submitted : AssignmentWorkflowState
    data object AiAssistedPendingTeacher : AssignmentWorkflowState
    data class ReturnedForRevision(val notes: String) : AssignmentWorkflowState
    data object Completed : AssignmentWorkflowState
}

sealed interface SchoolJoinState {
    data object NotJoined : SchoolJoinState
    data object PendingApproval : SchoolJoinState
    data object VerifiedInClass : SchoolJoinState
    data class Rejected(val reason: String) : SchoolJoinState
}
