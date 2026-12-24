package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class BookPageFlipGeometryTest {
    @Test
    fun frontFaceKeepsNormalTextOrientation() {
        assertEquals(1f, BookPageFlipGeometry.horizontalScale(0f), 0f)
        assertEquals(1f, BookPageFlipGeometry.horizontalScale(90f), 0f)
        assertEquals(1f, BookPageFlipGeometry.horizontalScale(-90f), 0f)
    }

    @Test
    fun backFaceIsCorrectedForBothTurnDirections() {
        assertEquals(-1f, BookPageFlipGeometry.horizontalScale(91f), 0f)
        assertEquals(-1f, BookPageFlipGeometry.horizontalScale(180f), 0f)
        assertEquals(-1f, BookPageFlipGeometry.horizontalScale(-91f), 0f)
        assertEquals(-1f, BookPageFlipGeometry.horizontalScale(-180f), 0f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonFiniteRotationIsRejected() {
        BookPageFlipGeometry.horizontalScale(Float.NaN)
    }
}
