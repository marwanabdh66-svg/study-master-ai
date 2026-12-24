package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CircuitLessonLabTest {
    @Test fun lampLightsOnlyWhenWiresAndSwitchCompleteCircuit() {
        val open = CircuitLabState()
        assertFalse(open.bulbIsLit())
        assertEquals(0.0, open.currentAmps(), 0.0001)
        assertTrue(open.toggleSwitch().bulbIsLit())
        assertFalse(open.toggleWireConnection().toggleSwitch().bulbIsLit())
    }

    @Test fun eachWireCanBeDisconnectedAndReconnectedIndependently() {
        val closed = CircuitLabState(switchClosed = true)
        assertTrue(closed.bulbIsLit())
        val disconnected = closed.toggleWire(2)
        assertFalse(disconnected.isWireConnected(2))
        assertTrue(disconnected.isWireConnected(1))
        assertTrue(disconnected.isWireConnected(3))
        assertFalse(disconnected.bulbIsLit())
        assertTrue(disconnected.toggleWire(2).bulbIsLit())
        assertFalse(runCatching { closed.toggleWire(4) }.isSuccess)
    }

    @Test fun resistanceChangesCurrentAccordingToOhmsLaw() {
        val base = CircuitLabState(switchClosed = true)
        assertEquals(2.0, base.currentAmps(), 0.0001)
        assertEquals(1.5, base.changeResistance(1.0).currentAmps(), 0.0001)
        assertEquals(3.0, base.changeResistance(-1.0).currentAmps(), 0.0001)
    }

    @Test fun resistanceAndVoltageStayWithinSafeSimulationBounds() {
        val state = CircuitLabState(switchClosed = true)
        assertEquals(1.0, state.changeResistance(-100.0).resistance, 0.0001)
        assertEquals(100.0, state.changeResistance(1000.0).resistance, 0.0001)
        assertFalse(state.copy(voltage = Double.NaN).isValid())
        assertFalse(state.copy(voltage = 25.0).isValid())
    }
}
