package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinatePlaneLabTest {
    @Test fun coordinatesWithinGridAreValid() {
        assertTrue(CoordinatePoint(0, 0).isValid())
        assertTrue(CoordinatePoint(-10, 10).isValid())
        assertTrue(CoordinatePoint(5, -7).isValid())
    }

    @Test fun coordinatesOutsideGridOrInvalidLimitsAreRejected() {
        assertFalse(CoordinatePoint(11, 0).isValid())
        assertFalse(CoordinatePoint(0, -11).isValid())
        assertFalse(CoordinatePoint(1, 1).isValid(0))
        assertFalse(CoordinatePoint(1, 1).isValid(51))
    }
}
