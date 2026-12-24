package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversalLabCatalogTest {
    @Test
    fun allStarterExperimentsHaveValidBoundedSpecifications() {
        assertTrue(UniversalLabCatalog.experiments.size >= 15)
        assertTrue(UniversalLabCatalog.experiments.all { it.isValid() })
        assertEquals(
            UniversalLabCatalog.experiments.map { it.id }.distinct().size,
            UniversalLabCatalog.experiments.size
        )
    }

    @Test
    fun everyDomainHasAtLeastOneValidExperiment() {
        LabDomain.values().forEach { domain ->
            val experiments = UniversalLabCatalog.forDomain(domain)
            assertTrue("Missing experiment for $domain", experiments.isNotEmpty())
            assertTrue(experiments.all(LabExperimentSpec::isValid))
        }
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
        assertEquals(LabDomain.EARTH_SCIENCE, UniversalLabCatalog.resolveDomain("علوم الأرض"))
        assertEquals(LabDomain.GENERAL_SCIENCE, UniversalLabCatalog.resolveDomain("علوم عامة"))
    }

    @Test
    fun evaluatesExistingElectricalDensityAndCyberExperiments() {
        val ohm = UniversalLabCatalog.experiments.single { it.id == "physics-ohm" }
        assertEquals(2.0, UniversalLabEngine.evaluate(ohm, 12.0, 6.0).value, 0.0001)
        val density = UniversalLabCatalog.experiments.single { it.id == "chemistry-density" }
        assertEquals(3.0, UniversalLabEngine.evaluate(density, 18.0, 6.0).value, 0.0001)
        val cyber = UniversalLabCatalog.experiments.single { it.id == "cyber-risk" }
        assertEquals(58.0, UniversalLabEngine.evaluate(cyber, 70.0, 40.0).value, 0.0001)
        assertFalse(runCatching { UniversalLabEngine.evaluate(ohm, 12.0, 0.0) }.isSuccess)
        assertFalse(runCatching { UniversalLabEngine.evaluate(ohm, Double.NaN, 6.0) }.isSuccess)
        assertFalse(runCatching { UniversalLabEngine.evaluate(ohm, 30.0, 6.0) }.isSuccess)
    }

    @Test
    fun mathematicsExperimentsCalculateTriangleAreaAndHypotenuse() {
        val triangle = UniversalLabCatalog.experiments.single { it.id == "math-triangle" }
        assertEquals(20.0, UniversalLabEngine.evaluate(triangle, 8.0, 5.0).value, 0.0001)
        val rectangle = UniversalLabCatalog.experiments.single { it.id == "math-area" }
        assertEquals("سم²", UniversalLabEngine.evaluate(rectangle, 5.0, 3.0).label)
        val pythagoras = UniversalLabCatalog.experiments.single { it.id == "math-pythagoras" }
        assertEquals(5.0, UniversalLabEngine.evaluate(pythagoras, 3.0, 4.0).value, 0.0001)
    }

    @Test
    fun physicsExperimentsCalculateSpeedForceAndKineticEnergy() {
        val speed = UniversalLabCatalog.experiments.single { it.id == "physics-speed" }
        assertEquals(10.0, UniversalLabEngine.evaluate(speed, 100.0, 10.0).value, 0.0001)
        assertEquals("متر/ثانية", UniversalLabEngine.evaluate(speed, 100.0, 10.0).label)
        val gears = UniversalLabCatalog.experiments.single { it.id == "engineering-gears" }
        assertEquals("نسبة", UniversalLabEngine.evaluate(gears, 20.0, 40.0).label)
        val force = UniversalLabCatalog.experiments.single { it.id == "physics-force" }
        assertEquals(10.0, UniversalLabEngine.evaluate(force, 5.0, 2.0).value, 0.0001)
        val energy = UniversalLabCatalog.experiments.single { it.id == "physics-energy" }
        assertEquals(16.0, UniversalLabEngine.evaluate(energy, 2.0, 4.0).value, 0.0001)
    }

    @Test
    fun chemistryMolarityRejectsZeroVolume() {
        val spec = UniversalLabCatalog.experiments.single { it.id == "chemistry-molarity" }
        assertEquals(0.5, UniversalLabEngine.evaluate(spec, 1.0, 2.0).value, 0.0001)
        assertFalse(runCatching { UniversalLabEngine.evaluate(spec, 1.0, 0.0) }.isSuccess)
    }

    @Test
    fun biologyPercentageChangeAndMedicalRateUseSyntheticInputs() {
        val growth = UniversalLabCatalog.experiments.single { it.id == "biology-growth" }
        assertEquals(25.0, UniversalLabEngine.evaluate(growth, 100.0, 125.0).value, 0.0001)
        val medical = UniversalLabCatalog.experiments.single { it.id == "medicine-vitals" }
        assertEquals(12.0, UniversalLabEngine.evaluate(medical, 120.0, 10.0).value, 0.0001)
        assertEquals("مل/دقيقة", UniversalLabEngine.evaluate(medical, 120.0, 10.0).label)
        assertTrue(medical.safetyNote.contains("ليست"))
    }

    @Test
    fun cellTransportAndSyntheticHeartRateUseDedicatedModels() {
        val cell = UniversalLabCatalog.experiments.single { it.id == "biology-cell" }
        assertEquals(30.0, UniversalLabEngine.evaluate(cell, 60.0, 50.0).value, 0.0001)
        val heart = UniversalLabCatalog.experiments.single { it.id == "medicine-heart-rate" }
        assertEquals(80.0, UniversalLabEngine.evaluate(heart, 20.0, 15.0).value, 0.0001)
        assertEquals("نبضة/دقيقة", UniversalLabEngine.evaluate(heart, 20.0, 15.0).label)
        assertFalse(runCatching { UniversalLabEngine.evaluate(heart, 20.0, 0.0) }.isSuccess)
    }

    @Test
    fun economicsLabCalculatesSimpleAnnualInterest() {
        val economics = UniversalLabCatalog.experiments.single { it.id == "economics-simple-interest" }
        assertEquals(50.0, UniversalLabEngine.evaluate(economics, 1000.0, 5.0).value, 0.0001)
        assertEquals("عائد سنوي افتراضي", UniversalLabEngine.evaluate(economics, 1000.0, 5.0).label)
    }

    @Test
    fun geographyMapScaleConvertsMapDistanceToGroundDistance() {
        val map = UniversalLabCatalog.experiments.single { it.id == "geography-map-scale" }
        assertEquals(5.0, UniversalLabEngine.evaluate(map, 5.0, 100_000.0).value, 0.0001)
        assertEquals("كم افتراضي", UniversalLabEngine.evaluate(map, 5.0, 100_000.0).label)
    }

    @Test
    fun astronomyLabUsesSimplifiedKeplerOrbitRelation() {
        val orbit = UniversalLabCatalog.experiments.single { it.id == "astronomy-orbit" }
        assertEquals(1.0, UniversalLabEngine.evaluate(orbit, 1.0, 1.0).value, 0.0001)
        assertEquals(kotlin.math.sqrt(8.0), UniversalLabEngine.evaluate(orbit, 2.0, 1.0).value, 0.0001)
    }

    @Test
    fun computerScienceLabEstimatesAlgorithmOperationCount() {
        val algorithm = UniversalLabCatalog.experiments.single { it.id == "computer-algorithm" }
        assertEquals(100.0, UniversalLabEngine.evaluate(algorithm, 10.0, 10.0).value, 0.0001)
    }

    @Test
    fun bridgeLabCalculatesSyntheticSafetyFactor() {
        val bridge = UniversalLabCatalog.experiments.single { it.id == "engineering-bridge" }
        assertEquals(2.0, UniversalLabEngine.evaluate(bridge, 500.0, 250.0).value, 0.0001)
        assertEquals("معامل أمان افتراضي", UniversalLabEngine.evaluate(bridge, 500.0, 250.0).label)
        assertFalse(runCatching { UniversalLabEngine.evaluate(bridge, 500.0, 0.0) }.isSuccess)
    }

    @Test
    fun chemicalReactionLabChecksAtomConservation() {
        val reaction = UniversalLabCatalog.experiments.single { it.id == "chemistry-reaction" }
        val balanced = UniversalLabEngine.evaluate(reaction, 12.0, 12.0)
        assertEquals(0.0, balanced.value, 0.0001)
        assertTrue(balanced.explanation.contains("متوازن"))
        val unbalanced = UniversalLabEngine.evaluate(reaction, 12.0, 10.0)
        assertEquals(2.0, unbalanced.value, 0.0001)
        assertTrue(unbalanced.explanation.contains("فرق"))
    }

    @Test
    fun engineeringMotorCalculatesMechanicalPower() {
        val motor = UniversalLabCatalog.experiments.single { it.id == "engineering-motor" }
        assertEquals(600.0, UniversalLabEngine.evaluate(motor, 12.0, 50.0).value, 0.0001)
        assertEquals("واط", UniversalLabEngine.evaluate(motor, 12.0, 50.0).label)
    }

    @Test
    fun topicLookupReturnsOnlyTheMatchingDomainExperiments() {
        val chemistry = UniversalLabCatalog.forTopic("الكيمياء العضوية")
        assertTrue(chemistry.isNotEmpty())
        assertTrue(chemistry.all { it.domain == LabDomain.CHEMISTRY })
        val cyber = UniversalLabCatalog.forTopic("الأمن السيبراني")
        assertTrue(cyber.isNotEmpty())
        assertTrue(cyber.all { it.domain == LabDomain.CYBERSECURITY })
        assertEquals(LabDomain.ASTRONOMY, UniversalLabCatalog.forTopic("علم الفلك").single().domain)
        assertEquals(LabDomain.GEOGRAPHY, UniversalLabCatalog.forTopic("الجغرافيا والخرائط").single().domain)
        assertEquals(LabDomain.ECONOMICS, UniversalLabCatalog.forTopic("الاقتصاد والادخار").single().domain)
        assertEquals(LabDomain.COMPUTER_SCIENCE, UniversalLabCatalog.forTopic("علوم الحاسوب والبرمجة").single().domain)
    }

    @Test
    fun safetyWarningsAreRequiredAndBounded() {
        val unsafe = UniversalLabCatalog.experiments.first().copy(safetyNote = " ")
        assertFalse(unsafe.isValid())
        val oversized = UniversalLabCatalog.experiments.first().copy(safetyNote = "x".repeat(501))
        assertFalse(oversized.isValid())
    }
}
