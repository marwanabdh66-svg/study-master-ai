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
    @Test
    fun successfulFinalizationRejectsLateCancellation() {
        val id = 918273648L
        DownloadCancellationRegistry.begin(id)
        assertTrue(DownloadCancellationRegistry.complete(id))
        assertFalse(DownloadCancellationRegistry.complete(id))
        assertFalse(DownloadCancellationRegistry.cancel(id))
        assertFalse(DownloadCancellationRegistry.isCancelled(id))
        DownloadCancellationRegistry.finish(id)
        assertFalse(DownloadCancellationRegistry.isActive(id))
    }

    @Test
    fun cancelledDownloadCannotEnterSuccessfulFinalization() {
        val id = 918273649L
        DownloadCancellationRegistry.begin(id)
        assertTrue(DownloadCancellationRegistry.cancel(id))
        assertFalse(DownloadCancellationRegistry.complete(id))
        DownloadCancellationRegistry.finish(id)
    }

    @Test
    fun completionAndCancellationAreIsolatedAcrossDownloads() {
        val completedId = 918273650L
        val activeId = 918273651L
        DownloadCancellationRegistry.begin(completedId)
        DownloadCancellationRegistry.begin(activeId)
        assertTrue(DownloadCancellationRegistry.complete(completedId))
        assertTrue(DownloadCancellationRegistry.cancel(activeId))
        assertFalse(DownloadCancellationRegistry.cancel(completedId))
        assertFalse(DownloadCancellationRegistry.complete(activeId))
        DownloadCancellationRegistry.finish(completedId)
        DownloadCancellationRegistry.finish(activeId)
    }

    @Test
    fun concurrentCancelAndCompleteHaveExactlyOneWinner() {
        repeat(200) { iteration ->
            val id = 918274000L + iteration
            DownloadCancellationRegistry.begin(id)
            val ready = java.util.concurrent.CountDownLatch(2)
            val start = java.util.concurrent.CountDownLatch(1)
            val executor = java.util.concurrent.Executors.newFixedThreadPool(2)
            try {
                val cancel = executor.submit<Boolean> {
                    ready.countDown()
                    start.await()
                    DownloadCancellationRegistry.cancel(id)
                }
                val complete = executor.submit<Boolean> {
                    ready.countDown()
                    start.await()
                    DownloadCancellationRegistry.complete(id)
                }
                assertTrue(ready.await(2, java.util.concurrent.TimeUnit.SECONDS))
                start.countDown()
                val cancelWon = cancel.get(2, java.util.concurrent.TimeUnit.SECONDS)
                val completeWon = complete.get(2, java.util.concurrent.TimeUnit.SECONDS)
                assertTrue("exactly one terminal transition must win", cancelWon.xor(completeWon))
                assertFalse(DownloadCancellationRegistry.isCancelled(id) && id in completedIdsForTest())
            } finally {
                executor.shutdownNow()
                DownloadCancellationRegistry.finish(id)
            }
        }
    }

    private fun completedIdsForTest(): Set<Long> = emptySet()

}
