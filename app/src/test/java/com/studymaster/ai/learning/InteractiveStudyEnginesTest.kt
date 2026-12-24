package com.studymaster.ai.learning

import org.junit.Assert.*
import org.junit.Test

class InteractiveStudyEnginesTest {
    @Test fun bookSessionClampsNavigationAndZoom() {
        val session = InteractiveStudyBookSession("book-1", 8)
        assertEquals(0, session.previousPage().pageIndex)
        assertEquals(7, session.goToPage(8).pageIndex)
        assertEquals(7, session.goToPage(8).nextPage().pageIndex)
        assertEquals(4f, session.zoomBy(10f).zoom)
        assertEquals(1f, session.zoomBy(0.01f).zoom)
        assertTrue(session.copy(lowPowerMode = true).lowPowerMode)
    }

    @Test(expected = IllegalArgumentException::class)
    fun bookRejectsInvalidPage() { InteractiveStudyBookSession("b", 4).goToPage(0) }

    @Test fun openCircuitDoesNotLightBulb() {
        val wires = listOf(
            CircuitWire(ElectricCircuitSimulator.BATTERY_POSITIVE, ElectricCircuitSimulator.SWITCH_LEFT),
            CircuitWire(ElectricCircuitSimulator.SWITCH_RIGHT, ElectricCircuitSimulator.BULB_LEFT),
            CircuitWire(ElectricCircuitSimulator.BULB_RIGHT, ElectricCircuitSimulator.BATTERY_NEGATIVE)
        )
        val result = ElectricCircuitSimulator.evaluate(CircuitSimulationInput(wires, false, 12.0, 6.0))
        assertFalse(result.bulbLit)
        assertEquals(0.0, result.currentAmps, 0.0)
    }

    @Test fun closedCircuitCalculatesCurrent() {
        val wires = listOf(
            CircuitWire(ElectricCircuitSimulator.BATTERY_POSITIVE, ElectricCircuitSimulator.SWITCH_LEFT),
            CircuitWire(ElectricCircuitSimulator.SWITCH_RIGHT, ElectricCircuitSimulator.BULB_LEFT),
            CircuitWire(ElectricCircuitSimulator.BULB_RIGHT, ElectricCircuitSimulator.BATTERY_NEGATIVE)
        )
        val result = ElectricCircuitSimulator.evaluate(CircuitSimulationInput(wires, true, 12.0, 6.0))
        assertTrue(result.bulbLit)
        assertEquals(2.0, result.currentAmps, 0.0001)
    }

    @Test fun geometryRespondsToChangedDimensions() {
        val result = InteractiveGeometryLab.rectangle(3.0, 4.0)
        assertEquals(14.0, result.perimeter, 0.0001)
        assertEquals(12.0, result.area, 0.0001)
        assertEquals(5.0, result.diagonal, 0.0001)
    }

    @Test fun embeddedActivityIsFilteredByGrade() {
        val activity = EmbeddedLessonActivity(
            "geometry-1", "math", "قياس المستطيل", LessonActivityKind.GEOMETRY,
            setOf("سابع"), "curriculum-reference"
        )
        assertTrue(activity.isVisibleFor("سابع"))
        assertFalse(activity.isVisibleFor("ثامن"))
    }
}
