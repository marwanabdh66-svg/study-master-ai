package com.studymaster.ai.data.local

import android.app.DownloadManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadSnapshotTest {
    @Test
    fun computesBoundedProgressWhenServerProvidesContentLength() {
        val snapshot = DownloadSnapshot(
            downloadId = 12L,
            status = DownloadManager.STATUS_RUNNING,
            bytesDownloaded = 25L,
            totalBytes = 100L,
            reason = 0
        )
        assertEquals(0.25f, snapshot.progress!!, 0.0001f)
        assertTrue(snapshot.isActive)
    }

    @Test
    fun progressRemainsUnknownWhenServerOmitsContentLength() {
        val snapshot = DownloadSnapshot(
            downloadId = 13L,
            status = DownloadManager.STATUS_RUNNING,
            bytesDownloaded = 25L,
            totalBytes = -1L,
            reason = 0
        )
        assertNull(snapshot.progress)
    }

    @Test
    fun progressNeverExceedsOne() {
        val snapshot = DownloadSnapshot(
            downloadId = 14L,
            status = DownloadManager.STATUS_RUNNING,
            bytesDownloaded = 150L,
            totalBytes = 100L,
            reason = 0
        )
        assertEquals(1f, snapshot.progress!!, 0.0001f)
    }
}
