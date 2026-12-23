package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversalLabCatalogTest {
    @Test
    fun allStarterExperimentsHaveValidBoundedSpecifications() {
        assertTrue(UniversalLabCatalog.experiments.size >= 8)
        assertTrue(UniversalLabCatalog.experiments.all { it.isValid() })
        assertEquals(
            UniversalLabCatalog.experiments.map { it.id }.distinct().size,
            UniversalLabCatalog.experiments.size
        )
    }

    @Test
    fun resolvesCommonSchoolAndProfessionalDomains() {
        assertEquals(LabDomain.MATHEMATICS, UniversalLabCatalog.resolveDomain("الرياضيات"))
        assertEquals(LabDomain.PHYSICS, UniversalLabCatalog.resolveDomain("الفيزياء والكهرباء"))
        assertEquals(LabDomain.CHEMISTRY, UniversalLabCatalog.resolveDomain("الكيمياء"))
        assertEquals(LabDomain.BIOLOGY, UniversalLabCatalog.resolveDomain("الأحياء والوراثة"))
        assertEquals(LabDomain.MEDICINE, UniversalLabCatalog.resolveDomain("الطب والتشريح"))
        assertEquals(LabDomain.ENGINEERING, UniversalLabCatalog.resolveDomain("الهندسة الميكانيكية"))
        assertEquals(LabDomain.CYBERSECURITY, UniversalLabCatalog.resolveDomain("الأمن السيبراني"))
    }

    @Test
    fun evaluatesAdjustableExperimentsAndRejectsInvalidInputs() {
        val ohm = UniversalLabCatalog.experiments.first { it.id == "physics-ohm" }
        assertEquals(2.0, UniversalLabEngine.evaluate(ohm, 12.0, 6.0).value, 0.0001)
        val density = UniversalLabCatalog.experiments.first { it.id == "chemistry-density" }
        assertEquals(3.0, UniversalLabEngine.evaluate(density, 18.0, 6.0).value, 0.0001)
        val cyber = UniversalLabCatalog.experiments.first { it.id == "cyber-risk" }
        assertEquals(58.0, UniversalLabEngine.evaluate(cyber, 70.0, 40.0).value, 0.0001)
        assertFalse(runCatching { UniversalLabEngine.evaluate(ohm, 12.0, 0.0) }.isSuccess)
        assertFalse(runCatching { UniversalLabEngine.evaluate(ohm, Double.NaN, 6.0) }.isSuccess)
        assertFalse(runCatching { UniversalLabEngine.evaluate(ohm, 30.0, 6.0) }.isSuccess)
    }

    @Test
    fun topicLookupReturnsOnlyTheMatchingDomainExperiments() {
        val chemistry = UniversalLabCatalog.forTopic("الكيمياء العضوية")
        assertTrue(chemistry.isNotEmpty())
        assertTrue(chemistry.all { it.domain == LabDomain.CHEMISTRY })
        val cyber = UniversalLabCatalog.forTopic("الأمن السيبراني")
        assertTrue(cyber.isNotEmpty())
        assertTrue(cyber.all { it.domain == LabDomain.CYBERSECURITY })
    }

    @Test
    fun safetyWarningsAreRequiredAndBounded() {
        val unsafe = UniversalLabCatalog.experiments.first().copy(safetyNote = " ")
        assertFalse(unsafe.isValid())
        val oversized = UniversalLabCatalog.experiments.first().copy(safetyNote = "x".repeat(501))
        assertFalse(oversized.isValid())
    }
}
