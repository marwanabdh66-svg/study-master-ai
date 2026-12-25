package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResourceDownloadRetryPolicyTest {
    @Test
    fun retriesOnlyWhileAttemptCountIsBelowConfiguredLimit() {
        assertTrue(ResourceDownloadRetryPolicy.shouldRetry(0, 3))
        assertTrue(ResourceDownloadRetryPolicy.shouldRetry(1, 3))
        assertTrue(ResourceDownloadRetryPolicy.shouldRetry(2, 3))
        assertFalse(ResourceDownloadRetryPolicy.shouldRetry(3, 3))
        assertFalse(ResourceDownloadRetryPolicy.shouldRetry(4, 3))
    }

    @Test
    fun zeroRetryLimitDisablesRetries() {
        assertFalse(ResourceDownloadRetryPolicy.shouldRetry(0, 0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeAttemptCount() {
        ResourceDownloadRetryPolicy.shouldRetry(-1, 3)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeRetryLimit() {
        ResourceDownloadRetryPolicy.shouldRetry(0, -1)
    }
}
