package com.studymaster.ai.data.local

import com.studymaster.ai.data.catalog.ContentUsageRights
import org.junit.Assert.*
import org.junit.Test

class OfflineBundleManifestTest {
    private fun item(id: String = "book-1", scope: String = "student-a") = OfflineBundleItem(
        id, scope, "https://example.org/book.pdf", 1024,
        "a".repeat(64), ContentUsageRights.OPEN_LICENSE
    )

    @Test fun validBundleIsBoundToStudentAndComputesSize() {
        val manifest = OfflineBundleManifest("bundle", "student-a", "1", listOf(item()))
        assertTrue(manifest.validateFor("student-a").isEmpty())
        assertEquals(1024L, manifest.totalExpectedBytes())
    }

    @Test fun bundleRejectsCrossStudentAndDuplicateResources() {
        val manifest = OfflineBundleManifest("bundle", "student-a", "1", listOf(item(), item()))
        val errors = manifest.validateFor("student-b")
        assertTrue("student_scope_mismatch" in errors)
        assertTrue("duplicate_resource" in errors)
        assertTrue("ineligible_resource" in errors)
    }

    @Test fun rejectsMalformedBundleIdentityAndVersion() {
        val valid = OfflineBundleManifest("bundle-1", "student-a", "v1.0", listOf(item()))
        assertTrue(valid.validateFor("student-a").isEmpty())
        assertTrue("bundle_id_invalid" in valid.copy(bundleId = "../bundle").validateFor("student-a"))
        assertTrue("bundle_id_invalid" in valid.copy(bundleId = "x").validateFor("student-a"))
        assertTrue("version_invalid" in valid.copy(version = "../latest").validateFor("student-a"))
        assertTrue("version_invalid" in valid.copy(version = " ").validateFor("student-a"))
        assertTrue("student_scope_mismatch" in valid.copy(studentScopeId = "x".repeat(161)).validateFor("student-a"))
    }

    @Test fun totalSizeOverflowIsNotSilentlyWrapped() {
        val largeItems = listOf(
            item("book-a").copy(expectedBytes = Long.MAX_VALUE),
            item("book-b").copy(expectedBytes = 1L)
        )
        val manifest = OfflineBundleManifest("bundle-1", "student-a", "v1", largeItems)
        org.junit.Assert.assertThrows(ArithmeticException::class.java) {
            manifest.totalExpectedBytes()
        }
    }

    @Test fun restrictedContentCannotEnterOfflineBundle() {
        val restricted = item().copy(usageRights = ContentUsageRights.RESTRICTED)
        assertFalse(restricted.isEligible("student-a"))
    }

    @Test fun rejectsMissingSizeChecksumAndUnsafeSourceUrlsBeforeDownload() {
        val valid = item()
        assertFalse(valid.copy(expectedBytes = null).isEligible("student-a"))
        assertFalse(valid.copy(sha256 = null).isEligible("student-a"))
        assertFalse(valid.copy(sha256 = "invalid").isEligible("student-a"))
        assertFalse(valid.copy(sourceUrl = "http://example.org/book.pdf").isEligible("student-a"))
        assertFalse(valid.copy(sourceUrl = "https://192.168.1.1/book.pdf").isEligible("student-a"))
        assertFalse(valid.copy(sourceUrl = "https://user:pass@example.org/book.pdf").isEligible("student-a"))
    }

    @Test fun rejectsMalformedResourceAndStudentScopeIdentifiers() {
        val valid = item()
        assertFalse(valid.copy(resourceId = "../book").isEligible("student-a"))
        assertFalse(valid.copy(studentScopeId = " ").isEligible("student-a"))
        assertFalse(valid.copy(studentScopeId = "student-b").isEligible("student-a"))
    }

    @Test fun partialDownloadCannotBeMarkedOfflineReady() {
        assertEquals(
            OfflineBundleState.VERIFYING,
            OfflineBundleStateMachine.transition(OfflineBundleState.DOWNLOADING, OfflineBundleState.VERIFYING)
        )
        assertEquals(
            OfflineBundleState.AVAILABLE_OFFLINE,
            OfflineBundleStateMachine.transition(OfflineBundleState.VERIFYING, OfflineBundleState.AVAILABLE_OFFLINE)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTransitionIsRejected() {
        OfflineBundleStateMachine.transition(OfflineBundleState.DOWNLOADING, OfflineBundleState.AVAILABLE_OFFLINE)
    }
}
