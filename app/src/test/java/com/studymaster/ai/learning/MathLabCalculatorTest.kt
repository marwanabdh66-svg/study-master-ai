package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MathLabCalculatorTest {
    @Test fun respectsOperatorPrecedenceAndParentheses() {
        assertEquals(14.0, MathLabCalculator.evaluate("2 + 3 * 4"), 0.0001)
        assertEquals(20.0, MathLabCalculator.evaluate("(2 + 3) * 4"), 0.0001)
        assertEquals(-5.0, MathLabCalculator.evaluate("-(2 + 3)"), 0.0001)
    }

    @Test fun rejectsDivisionByZeroAndTrailingCode() {
        assertThrows(IllegalArgumentException::class.java) {
            MathLabCalculator.evaluate("10 / 0")
        }
        assertThrows(IllegalArgumentException::class.java) {
            MathLabCalculator.evaluate("1 + 2; malicious")
        }
    }

    @Test fun rejectsEmptyAndNonFiniteExpressions() {
        assertThrows(IllegalArgumentException::class.java) {
            MathLabCalculator.evaluate(" ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            MathLabCalculator.evaluate("999999999999999999999999999999999999999999")
        }
    }
}
