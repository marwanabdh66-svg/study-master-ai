package com.studymaster.ai.data.local

import com.studymaster.ai.data.catalog.ContentUsageRights

enum class OfflineBundleState { READY, DOWNLOADING, PAUSED, VERIFYING, AVAILABLE_OFFLINE, FAILED }

data class OfflineBundleItem(
    val resourceId: String,
    val studentScopeId: String,
    val sourceUrl: String,
    val expectedBytes: Long?,
    val sha256: String?,
    val usageRights: ContentUsageRights
) {
    fun isEligible(scopeId: String): Boolean =
        resourceId.matches(Regex("[A-Za-z0-9._-]{2,160}")) &&
            studentScopeId.isNotBlank() && studentScopeId.length <= 160 &&
            studentScopeId == scopeId && scopeId.isNotBlank() && scopeId.length <= 160 &&
            ResourceDownloadUrlPolicy.isAllowed(sourceUrl) &&
            expectedBytes != null && expectedBytes > 0 &&
            sha256?.matches(Regex("[a-fA-F0-9]{64}")) == true &&
            usageRights in setOf(
                ContentUsageRights.PUBLIC_DOMAIN,
                ContentUsageRights.OPEN_LICENSE,
                ContentUsageRights.PERMISSION_GRANTED,
                ContentUsageRights.PERSONAL_USER_UPLOAD
            )
}

data class OfflineBundleManifest(
    val bundleId: String,
    val studentScopeId: String,
    val version: String,
    val items: List<OfflineBundleItem>
) {
    fun validateFor(scopeId: String): List<String> {
        val errors = mutableListOf<String>()
        if (!bundleId.matches(Regex("[A-Za-z0-9._-]{2,160}"))) errors += "bundle_id_invalid"
        if (!version.matches(Regex("[A-Za-z0-9._-]{1,64}"))) errors += "version_invalid"
        if (studentScopeId.isBlank() || studentScopeId.length > 160 ||
            scopeId.isBlank() || scopeId.length > 160 || studentScopeId != scopeId
        ) errors += "student_scope_mismatch"
        if (items.isEmpty()) errors += "bundle_empty"
        if (items.map { it.resourceId }.distinct().size != items.size) errors += "duplicate_resource"
        if (items.any { !it.isEligible(scopeId) }) errors += "ineligible_resource"
        return errors
    }

    fun totalExpectedBytes(): Long? {
        if (items.any { it.expectedBytes == null }) return null
        return items.fold(0L) { total, item -> Math.addExact(total, item.expectedBytes!!) }
    }
}

/** Explicit state transitions prevent a partial download from being presented as offline-ready. */
object OfflineBundleStateMachine {
    private val allowed = mapOf(
        OfflineBundleState.READY to setOf(OfflineBundleState.DOWNLOADING, OfflineBundleState.FAILED),
        OfflineBundleState.DOWNLOADING to setOf(OfflineBundleState.PAUSED, OfflineBundleState.VERIFYING, OfflineBundleState.FAILED),
        OfflineBundleState.PAUSED to setOf(OfflineBundleState.DOWNLOADING, OfflineBundleState.FAILED),
        OfflineBundleState.VERIFYING to setOf(OfflineBundleState.AVAILABLE_OFFLINE, OfflineBundleState.FAILED),
        OfflineBundleState.AVAILABLE_OFFLINE to setOf(OfflineBundleState.READY),
        OfflineBundleState.FAILED to setOf(OfflineBundleState.READY, OfflineBundleState.DOWNLOADING)
    )

    fun transition(from: OfflineBundleState, to: OfflineBundleState): OfflineBundleState {
        require(to in allowed[from].orEmpty()) { "invalid offline bundle state transition" }
        return to
    }
}
