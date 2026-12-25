package com.studymaster.ai.data.local

import com.studymaster.ai.data.catalog.ContentUsageRights
import org.junit.Assert.*
import org.junit.Test

class OfflineResourceVerifierTest {
    private val payload = "كتاب تعليمي".toByteArray(Charsets.UTF_8)
    private fun item() = VerifiedOfflineResource(
        "book-1", "student-a", payload, payload.size.toLong(),
        OfflineResourceVerifier.sha256(payload), ContentUsageRights.OPEN_LICENSE
    )

    @Test fun verifiesExactBytesAndChecksum() {
        val result = OfflineResourceVerifier.verify(item(), "student-a")
        assertTrue(result.isValid)
        assertNull(result.failureReason)
        assertEquals(payload.size.toLong(), result.actualBytes)
    }

    @Test fun rejectsTamperingAndTruncatedFiles() {
        assertEquals(
            "checksum_mismatch",
            OfflineResourceVerifier.verify(
                item().copy(bytes = payload.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }),
                "student-a"
            ).failureReason
        )
        assertEquals(
            "size_mismatch",
            OfflineResourceVerifier.verify(item().copy(bytes = byteArrayOf(1)), "student-a").failureReason
        )
    }

    @Test fun rejectsMalformedResourceAndOversizedStudentScopeIdentifiers() {
        assertEquals(
            "resource_id_invalid",
            OfflineResourceVerifier.verify(item().copy(resourceId = "../book"), "student-a").failureReason
        )
        assertEquals(
            "student_scope_mismatch",
            OfflineResourceVerifier.verify(item().copy(studentScopeId = "x".repeat(161)), "x".repeat(161)).failureReason
        )
    }

    @Test fun rejectsCrossStudentAndUnknownRights() {
        assertEquals(
            "student_scope_mismatch",
            OfflineResourceVerifier.verify(item(), "student-b").failureReason
        )
        assertEquals(
            "usage_rights_not_eligible",
            OfflineResourceVerifier.verify(item().copy(usageRights = ContentUsageRights.UNKNOWN), "student-a").failureReason
        )
    }
}
