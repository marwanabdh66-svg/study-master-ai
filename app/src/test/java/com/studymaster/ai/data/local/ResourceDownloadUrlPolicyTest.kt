package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResourceDownloadUrlPolicyTest {
    private fun sampleRecord() = StudyRecord(
        institutionId = "school-1",
        institutionName = "مدرسة",
        educationTrack = "مدرسي",
        programName = "صنعاء",
        levelName = "الثامن",
        semesterName = "",
        academicYear = "2026",
        courseCode = "SCI-8",
        courseName = "العلوم",
        sourceUrl = "https://example.edu/science.pdf",
        sourcePublisher = "المدرسة",
        edition = "2026",
        verificationStatus = "SOURCE_CHECKED",
        usageRights = "OPEN_LICENSE",
        updatedAtEpochMillis = 1L
    )

    @Test
    fun downloadRequiresVerifiedSourceAndExplicitlyPermittedRights() {
        assertTrue(ResourceDownloadUrlPolicy.canDownload(sampleRecord()))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(verificationStatus = "NEEDS_VERIFICATION")))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(verificationStatus = "UNVERIFIED")))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(verificationStatus = "OUTDATED")))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(verificationStatus = "REJECTED")))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(usageRights = "UNKNOWN")))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(usageRights = "RESTRICTED")))
        assertFalse(ResourceDownloadUrlPolicy.canDownload(sampleRecord().copy(sourceUrl = "http://example.edu/book")))
    }
    @Test
    fun onlyStandardHttpsUrlsWithHostsAndWithoutCredentialsAreAllowed() {
        assertTrue(ResourceDownloadUrlPolicy.isAllowed("https://example.edu/books/book.pdf"))
        assertTrue(ResourceDownloadUrlPolicy.isAllowed("HTTPS://example.edu/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed(null))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("http://example.edu/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https:///missing-host"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://user:pass@example.edu/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://example.edu:8443/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://example.edu/book#fragment"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://localhost/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://127.0.0.1/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://router.local/book"))
    }

    @Test
    fun filenameTokensAreBoundedAndContainOnlySafeCharacters() {
        assertEquals("school_name_2026", ResourceDownloadUrlPolicy.safeFileToken(" school/name 2026 ", "fallback"))
        assertEquals("fallback", ResourceDownloadUrlPolicy.safeFileToken(" !!! ", "fallback"))
        assertEquals(80, ResourceDownloadUrlPolicy.safeFileToken("x".repeat(100), "fallback").length)
    }
}


class ResourceDownloadOwnershipPolicyTest {
    @Test
    fun onlyCancelsDownloadsOwnedByThisAppAndAnotherStudent() {
        val active = ResourceDownloadOwnershipPolicy.scopeTag("student-a") + "file"
        val other = ResourceDownloadOwnershipPolicy.scopeTag("student-b") + "file"
        val unrelated = "A download created by another Android app"

        assertTrue(ResourceDownloadOwnershipPolicy.isOwnedByApp(active))
        assertTrue(ResourceDownloadOwnershipPolicy.belongsToStudent(active, "student-a"))
        assertFalse(ResourceDownloadOwnershipPolicy.belongsToStudent(other, "student-a"))
        assertTrue(ResourceDownloadOwnershipPolicy.isOwnedByApp(other))
        assertFalse(ResourceDownloadOwnershipPolicy.isOwnedByApp(unrelated))
        assertFalse(ResourceDownloadOwnershipPolicy.isOwnedByApp(null))
    }
}
