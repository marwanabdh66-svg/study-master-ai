package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookPageSwipeTest {
    @Test
    fun swipeLeftAdvancesAndSwipeRightGoesBack() {
        assertEquals(1, BookPageSwipe.targetPage(0, 5, -100f))
        assertEquals(2, BookPageSwipe.targetPage(3, 5, 100f))
    }

    @Test
    fun smallSwipeDoesNotChangePage() {
        assertNull(BookPageSwipe.targetPage(1, 5, -71f))
        assertNull(BookPageSwipe.targetPage(1, 5, 71f))
    }

    @Test
    fun swipesRespectFirstAndLastPageBoundaries() {
        assertNull(BookPageSwipe.targetPage(0, 5, 100f))
        assertNull(BookPageSwipe.targetPage(4, 5, -100f))
    }

    @Test
    fun invalidPageCountsAndNonFiniteGesturesAreRejected() {
        assertNull(BookPageSwipe.targetPage(0, 0, -100f))
        assertNull(BookPageSwipe.targetPage(5, 5, -100f))
        assertNull(BookPageSwipe.targetPage(1, 5, Float.NaN))
        assertNull(BookPageSwipe.targetPage(1, 5, 100f, Float.POSITIVE_INFINITY))
    }
    @Test
    fun rightToLeftSwipeDirectionAdvancesOnRightAndReturnsOnLeft() {
        assertEquals(1, BookPageSwipe.targetPage(0, 5, 100f, isRightToLeft = true))
        assertEquals(2, BookPageSwipe.targetPage(3, 5, -100f, isRightToLeft = true))
    }

    @Test
    fun rightToLeftSwipesRespectBookBoundaries() {
        assertNull(BookPageSwipe.targetPage(0, 5, -100f, isRightToLeft = true))
        assertNull(BookPageSwipe.targetPage(4, 5, 100f, isRightToLeft = true))
    }

}
