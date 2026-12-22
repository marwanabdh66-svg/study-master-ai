package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StepByStepMathSolverTest {
    @Test fun additionReturnsThreeWorkedSteps() {
        val solution = StepByStepMathSolver.solve("5", "+", "3")
        assertEquals(8.0, solution.result, 0.0)
        assertEquals(3, solution.steps.size)
        assertTrue(solution.steps[1].explanation.contains("5.0 + 3.0"))
    }

    @Test fun arabicIndicDigitsAndDecimalSeparatorAreAccepted() {
        val solution = StepByStepMathSolver.solve("١٢٫٥", "−".replace("−", "-"), "٢٫٥")
        assertEquals(10.0, solution.result, 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun divisionByZeroIsRejected() {
        StepByStepMathSolver.solve("10", "÷", "0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedOperatorIsRejected() {
        StepByStepMathSolver.solve("2", "^", "3")
    }
}
