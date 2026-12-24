package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookReadingProgressEntityTest {
    private fun progress() = BookReadingProgressEntity(
        studentScopeId = "student-scope-1",
        bookId = "book-physics-9",
        currentPageIndex = 12,
        zoom = 1.5f,
        updatedAtEpochMillis = 100L
    )

    @Test
    fun acceptsValidScopedReadingProgress() {
        assertTrue(progress().isValid())
    }

    @Test
    fun rejectsInvalidScopePageZoomAndTimestamp() {
        assertFalse(progress().copy(studentScopeId = " ").isValid())
        assertFalse(progress().copy(currentPageIndex = -1).isValid())
        assertFalse(progress().copy(zoom = Float.NaN).isValid())
        assertFalse(progress().copy(zoom = 3.5f).isValid())
        assertFalse(progress().copy(updatedAtEpochMillis = -1L).isValid())
    }
}
