package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ScienceLabCalculationsTest {
    @Test fun densityAndSpeedUseExpectedUnitsAndValues() {
        assertEquals(2.5, ScienceLabCalculations.density(50.0, 20.0).value, 0.0001)
        assertEquals("g/cm³", ScienceLabCalculations.density(50.0, 20.0).unit)
        assertEquals(4.0, ScienceLabCalculations.speed(20.0, 5.0).value, 0.0001)
        assertEquals("m/s", ScienceLabCalculations.speed(20.0, 5.0).unit)
    }

    @Test fun ohmsLawCalculatesCurrentAndRejectsInvalidResistance() {
        assertEquals(2.0, ScienceLabCalculations.ohmsLaw(12.0, 6.0).value, 0.0001)
        assertThrows(IllegalArgumentException::class.java) {
            ScienceLabCalculations.ohmsLaw(12.0, 0.0)
        }
    }

    @Test fun laboratoryInputsRejectNonFiniteAndInvalidMeasurements() {
        assertThrows(IllegalArgumentException::class.java) {
            ScienceLabCalculations.density(Double.NaN, 2.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ScienceLabCalculations.speed(10.0, 0.0)
        }
    }
}
