package com.studymaster.ai.data.local

import com.studymaster.ai.data.catalog.ContentUsageRights
import java.security.MessageDigest

data class VerifiedOfflineResource(
    val resourceId: String,
    val studentScopeId: String,
    val bytes: ByteArray,
    val expectedBytes: Long,
    val expectedSha256: String,
    val usageRights: ContentUsageRights
)

data class OfflineResourceVerification(
    val resourceId: String,
    val isValid: Boolean,
    val actualBytes: Long,
    val actualSha256: String,
    val failureReason: String?
)

/** Verifies the actual bytes before a downloaded item can be marked available offline. */
object OfflineResourceVerifier {
    fun verify(item: VerifiedOfflineResource, activeStudentScopeId: String): OfflineResourceVerification {
        val actualHash = sha256(item.bytes)
        val failure = when {
            !item.resourceId.matches(Regex("[A-Za-z0-9._-]{2,160}")) -> "resource_id_invalid"
            activeStudentScopeId.isBlank() || activeStudentScopeId.length > 160 ||
                item.studentScopeId.isBlank() || item.studentScopeId.length > 160 ||
                item.studentScopeId != activeStudentScopeId -> "student_scope_mismatch"
            item.expectedBytes <= 0 -> "expected_size_invalid"
            item.bytes.isEmpty() || item.bytes.size.toLong() != item.expectedBytes -> "size_mismatch"
            !item.expectedSha256.matches(Regex("[a-fA-F0-9]{64}")) -> "expected_checksum_invalid"
            !actualHash.equals(item.expectedSha256, ignoreCase = true) -> "checksum_mismatch"
            item.usageRights !in setOf(
                ContentUsageRights.PUBLIC_DOMAIN,
                ContentUsageRights.OPEN_LICENSE,
                ContentUsageRights.PERMISSION_GRANTED,
                ContentUsageRights.PERSONAL_USER_UPLOAD
            ) -> "usage_rights_not_eligible"
            else -> null
        }
        return OfflineResourceVerification(
            resourceId = item.resourceId,
            isValid = failure == null,
            actualBytes = item.bytes.size.toLong(),
            actualSha256 = actualHash,
            failureReason = failure
        )
    }

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
