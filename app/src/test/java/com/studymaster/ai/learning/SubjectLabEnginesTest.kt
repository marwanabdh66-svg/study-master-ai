package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SubjectLabEnginesTest {
    @Test
    fun chemistryCalculatesMolesAndConcentration() {
        assertEquals(2.0, ChemistryLabCalculations.amountOfSubstance(36.0, 18.0), 0.0001)
        assertEquals(1.0, ChemistryLabCalculations.molarConcentration(0.5, 0.5), 0.0001)
    }

    @Test
    fun chemistryRejectsInvalidMassMolarMassAndVolume() {
        assertThrows(IllegalArgumentException::class.java) {
            ChemistryLabCalculations.amountOfSubstance(-1.0, 18.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ChemistryLabCalculations.amountOfSubstance(18.0, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ChemistryLabCalculations.molarConcentration(1.0, 0.0)
        }
    }

    @Test
    fun geneticsCrossProducesFourCombinations() {
        val result = GeneticsLabEngine.cross("Aa", "Aa")
        assertEquals(4, result.offspringGenotypes.size)
        assertEquals(2, result.genotypeCounts["Aa"])
        assertEquals(1, result.genotypeCounts["AA"])
        assertEquals(1, result.genotypeCounts["aa"])
    }
}
