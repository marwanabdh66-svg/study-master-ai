package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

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
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://example.edu./book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://[::1]/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://2130706433/book"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://example.edu:444/book"))
    }

    @Test
    fun rejectsPrivateLoopbackLinkLocalAndSpecialUseDnsAnswers() {
        val blocked = listOf(
            "127.0.0.1", "10.0.0.8", "172.16.0.1", "192.168.1.1",
            "169.254.10.20", "100.64.0.1", "0.0.0.0", "224.0.0.1",
            "192.0.2.10", "198.51.100.10", "203.0.113.10"
        )
        blocked.forEach { host ->
            assertFalse(host, ResourceDownloadUrlPolicy.isPublicAddress(InetAddress.getByName(host)))
        }
    }

    @Test
    fun acceptsPublicUnicastDnsAnswers() {
        assertTrue(ResourceDownloadUrlPolicy.isPublicAddress(InetAddress.getByName("1.1.1.1")))
        assertTrue(ResourceDownloadUrlPolicy.isPublicAddress(InetAddress.getByName("8.8.8.8")))
    }

    @Test
    fun rejectsLocalAndDocumentationIpv6DnsAnswers() {
        listOf("::1", "fc00::1", "fe80::1", "2001:db8::1", "2001:10::1", "2001:20::1", "2002::1", "3fff::1").forEach { host ->
            assertFalse(host, ResourceDownloadUrlPolicy.isPublicAddress(InetAddress.getByName(host)))
        }
        assertTrue(ResourceDownloadUrlPolicy.isPublicAddress(InetAddress.getByName("2606:4700:4700::1111")))
    }

    @Test
    fun redirectTargetsMustPassTheSameHttpsHostPolicy() {
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("http://127.0.0.1/private"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://192.168.1.1/private"))
        assertFalse(ResourceDownloadUrlPolicy.isAllowed("https://localhost/private"))
        assertTrue(ResourceDownloadUrlPolicy.isAllowed("https://example.edu/resource.pdf"))
    }

    @Test
    fun filenameTokensAreBoundedAndContainOnlySafeCharacters() {
        assertEquals("school_name_2026", ResourceDownloadUrlPolicy.safeFileToken(" school/name 2026 ", "fallback"))
        assertEquals("fallback", ResourceDownloadUrlPolicy.safeFileToken(" !!! ", "fallback"))
        assertEquals(80, ResourceDownloadUrlPolicy.safeFileToken("x".repeat(100), "fallback").length)
    }
}
