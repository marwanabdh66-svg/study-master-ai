package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DownloadRangeResponseTest {
    @Test
    fun retryOffsetAlwaysReflectsCurrentPartialFileLength() {
        val partial = java.io.File.createTempFile("study-download", ".part")
        try {
            partial.writeBytes(ByteArray(400))
            assertEquals(400L, DownloadRangeResponse.currentOffset(partial))

            // A 416 response or a failed retry can delete/reset the partial file.
            assertEquals(true, partial.delete())
            assertEquals(0L, DownloadRangeResponse.currentOffset(partial))

            partial.writeBytes(ByteArray(125))
            assertEquals(125L, DownloadRangeResponse.currentOffset(partial))
        } finally {
            partial.delete()
        }
    }

    @Test
    fun acceptsRangeStartingAtExactPartialFileLength() {
        assertEquals(1000L, DownloadRangeResponse.totalLength("bytes 400-999/1000", 400L))
    }

    @Test
    fun rejectsRangeStartingAtDifferentOffset() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength("bytes 399-999/1000", 400L)
        }
    }

    @Test
    fun rejectsRangeThatStopsBeforeDeclaredResourceEnd() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength("bytes 400-499/1000", 400L)
        }
    }

    @Test
    fun rejectsMissingOrWildcardTotalLength() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength(null, 400L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength("bytes 400-999/*", 400L)
        }
    }

    @Test
    fun rejectsInvalidEndAndTotalBounds() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength("bytes 400-399/1000", 400L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength("bytes 400-1000/1000", 400L)
        }
    }

    @Test
    fun rejectsZeroOffsetForRangeResponse() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadRangeResponse.totalLength("bytes 0-999/1000", 0L)
        }
    }
}
