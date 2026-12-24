package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DownloadCancellationRegistryTest {
    @Test
    fun cancellationIsScopedToActiveDownloadAndClearedAfterFinish() {
        val id = 918273645L
        DownloadCancellationRegistry.begin(id)
        assertFalse(DownloadCancellationRegistry.isCancelled(id))
        assertTrue(DownloadCancellationRegistry.cancel(id))
        assertTrue(DownloadCancellationRegistry.isCancelled(id))
        try {
            DownloadCancellationRegistry.throwIfCancelled(id)
            fail("cancelled download must stop before validation or commit")
        } catch (_: java.io.IOException) {
            // Expected cancellation signal.
        }
        DownloadCancellationRegistry.finish(id)
        assertFalse(DownloadCancellationRegistry.isCancelled(id))
        assertFalse(DownloadCancellationRegistry.cancel(id))
    }

    @Test
    fun cancellationOfOneDownloadDoesNotAffectAnother() {
        val first = 918273646L
        val second = 918273647L
        DownloadCancellationRegistry.begin(first)
        DownloadCancellationRegistry.begin(second)
        DownloadCancellationRegistry.cancel(first)
        assertTrue(DownloadCancellationRegistry.isCancelled(first))
        assertFalse(DownloadCancellationRegistry.isCancelled(second))
        DownloadCancellationRegistry.finish(first)
        DownloadCancellationRegistry.finish(second)
    }
}
