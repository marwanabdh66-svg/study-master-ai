package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LabVisualKindTest {
    @Test
    fun everyCatalogExperimentHasADomainSpecificScene() {
        UniversalLabCatalog.experiments.forEach { experiment ->
            assertFalse(
                "Unexpected generic scene for ${experiment.id}",
                labVisualKind(experiment.id) == LabVisualKind.GENERAL_EXPERIMENT &&
                    experiment.domain != LabDomain.GENERAL_SCIENCE
            )
        }
    }

    @Test
    fun visualKindsCoverAllMajorDisciplines() {
        assertEquals(LabVisualKind.GEOMETRY, labVisualKind("math-triangle"))
        assertEquals(LabVisualKind.ELECTRIC_CIRCUIT, labVisualKind("physics-ohm"))
        assertEquals(LabVisualKind.MOLECULES, labVisualKind("chemistry-molarity"))
        assertEquals(LabVisualKind.DNA, labVisualKind("biology-genetics"))
        assertEquals(LabVisualKind.CELL_MEMBRANE, labVisualKind("biology-cell"))
        assertEquals(LabVisualKind.VITAL_MONITOR, labVisualKind("medicine-vitals"))
        assertEquals(LabVisualKind.MECHANICAL_SYSTEM, labVisualKind("engineering-gears"))
        assertEquals(LabVisualKind.STRUCTURE_BRIDGE, labVisualKind("engineering-bridge"))
        assertEquals(LabVisualKind.MOTOR, labVisualKind("engineering-motor"))
        assertEquals(LabVisualKind.ALGORITHM_FLOW, labVisualKind("computer-algorithm"))
        assertEquals(LabVisualKind.ORBITAL_SYSTEM, labVisualKind("astronomy-orbit"))
        assertEquals(LabVisualKind.MAP_SCALE, labVisualKind("geography-map-scale"))
        assertEquals(LabVisualKind.ECONOMIC_CHART, labVisualKind("economics-simple-interest"))
        assertEquals(LabVisualKind.DEFENSIVE_NETWORK, labVisualKind("cyber-risk"))
        assertEquals(LabVisualKind.EARTH_WEATHER, labVisualKind("earth-rainfall"))
    }
}
