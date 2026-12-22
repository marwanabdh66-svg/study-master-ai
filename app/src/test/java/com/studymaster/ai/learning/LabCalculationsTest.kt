package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class LabCalculationsTest {
    @Test
    fun calculatorRespectsOperatorPrecedenceAndParentheses() {
        assertEquals(14.0, MathLabCalculator.evaluate("2 + 3 * 4"), 0.0001)
        assertEquals(20.0, MathLabCalculator.evaluate("(2 + 3) * 4"), 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculatorRejectsDivisionByZero() {
        MathLabCalculator.evaluate("12 / (3 - 3)")
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculatorRejectsUnexpectedCodeLikeInput() {
        MathLabCalculator.evaluate("2 + system")
    }

    @Test
    fun scienceLabCalculatesDensity() {
        val result = ScienceLabCalculations.density(100.0, 20.0)
        assertEquals(5.0, result.value, 0.0001)
        assertEquals("g/cm³", result.unit)
    }

    @Test
    fun scienceLabCalculatesOhmsLaw() {
        assertEquals(2.0, ScienceLabCalculations.ohmsLaw(12.0, 6.0).value, 0.0001)
    }
}
