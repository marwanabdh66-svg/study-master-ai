package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FunctionGraphLabTest {
    @Test
    fun evaluatesLinearAndQuadraticFunctions() {
        assertEquals(5.0, FunctionGraphState(GraphFunctionKind.LINEAR, 2.0, 1.0).evaluate(2.0)!!, 0.0001)
        assertEquals(9.0, FunctionGraphState(GraphFunctionKind.QUADRATIC, 2.0, 1.0).evaluate(2.0)!!, 0.0001)
    }

    @Test
    fun reciprocalGraphLeavesTheSingularityUnplotted() {
        val state = FunctionGraphState(GraphFunctionKind.RECIPROCAL, 2.0, 0.0)
        assertNull(state.evaluate(0.0))
        assertTrue(state.samplePoints().size < 121)
    }

    @Test
    fun rejectsOutOfRangeAndNonFiniteInputs() {
        assertNull(FunctionGraphState().evaluate(Double.NaN))
        assertNull(FunctionGraphState().evaluate(11.0))
        assertTrue(FunctionGraphState().samplePoints(101).isNotEmpty())
    }
}
