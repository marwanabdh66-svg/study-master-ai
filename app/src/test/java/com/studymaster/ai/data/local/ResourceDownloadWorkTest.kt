package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ResourceDownloadWorkTest {
    @Test
    fun workKeyIsStableForOneRecordAndStudentScope() {
        val first = ResourceDownloadWork.workKey(42L, "student-scope-a")
        val repeated = ResourceDownloadWork.workKey(42L, "student-scope-a")
        assertEquals(first, repeated)
        assertFalse(first.contains("student-scope-a"))
    }

    @Test
    fun workKeySeparatesRecordsAndStudentProfiles() {
        val first = ResourceDownloadWork.workKey(42L, "student-scope-a")
        assertNotEquals(first, ResourceDownloadWork.workKey(43L, "student-scope-a"))
        assertNotEquals(first, ResourceDownloadWork.workKey(42L, "student-scope-b"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidRecordIdentity() {
        ResourceDownloadWork.workKey(0L, "student-scope-a")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankStudentScope() {
        ResourceDownloadWork.workKey(42L, " ")
    }
    @Test
    fun resumedRangeRequiresExactResponseBodyLength() {
        assertEquals(30L, DownloadRangeResponse.totalLength("bytes 10-19/30", 10L))
        DownloadRangeResponse.requireSegmentLength("bytes 10-19/30", 10L, 10L)
    }

    @Test
    fun resumedRangeRejectsShortOrLongResponseBodies() {
        assertFalse(runCatching {
            DownloadRangeResponse.requireSegmentLength("bytes 10-19/30", 10L, 9L)
        }.isSuccess)
        assertFalse(runCatching {
            DownloadRangeResponse.requireSegmentLength("bytes 10-19/30", 10L, 11L)
        }.isSuccess)
    }

    @Test
    fun resumedRangeRejectsMismatchedOffsetAndUnknownTotal() {
        assertFalse(runCatching {
            DownloadRangeResponse.requireSegmentLength("bytes 9-19/30", 10L, 11L)
        }.isSuccess)
        assertFalse(runCatching {
            DownloadRangeResponse.requireSegmentLength("bytes 10-19/*", 10L, 10L)
        }.isSuccess)
    }

}
