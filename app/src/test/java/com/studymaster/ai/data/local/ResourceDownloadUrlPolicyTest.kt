package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResourceDownloadUrlPolicyTest {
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
    }

    @Test
    fun filenameTokensAreBoundedAndContainOnlySafeCharacters() {
        assertEquals("school_name_2026", ResourceDownloadUrlPolicy.safeFileToken(" school/name 2026 ", "fallback"))
        assertEquals("fallback", ResourceDownloadUrlPolicy.safeFileToken(" !!! ", "fallback"))
        assertEquals(80, ResourceDownloadUrlPolicy.safeFileToken("x".repeat(100), "fallback").length)
    }
}
