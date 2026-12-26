package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DownloadRangeResponseTest {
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
