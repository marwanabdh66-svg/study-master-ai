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

    @Test fun restrictedContentCannotEnterOfflineBundle() {
        val restricted = item().copy(usageRights = ContentUsageRights.RESTRICTED)
        assertFalse(restricted.isEligible("student-a"))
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
