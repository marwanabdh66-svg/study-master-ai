package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookLabCoveragePolicyTest {
    private fun objectItem(id: String = "book-object-1", domain: LabDomain = LabDomain.PHYSICS) =
        BookLearningObject(
            objectId = id,
            bookId = "physics-grade-9",
            pageId = "page-12",
            domain = domain,
            displayName = "عنصر تعليمي",
            sourceReference = "https://example.edu/book/page-12"
        )

    @Test
    fun specializedBookLabRegistryCoversEveryUniversalExperimentWithMatchingSafety() {
        val experiments = UniversalLabCatalog.experiments
        val specialized = BookSpecializedLabCatalog.specs.associateBy { it.id }
        assertTrue(experiments.isNotEmpty())
        assertEquals(experiments.map { it.id }.toSet(), specialized.keys)
        experiments.forEach { experiment ->
            val registered = specialized[experiment.id]
            assertNotNull("missing specialized registration for ${experiment.id}", registered)
            assertEquals(experiment.domain, registered!!.domain)
            val expectedSafety = when (experiment.domain) {
                LabDomain.MEDICINE -> BookLabSafetyClass.CLINICAL_EDUCATION_ONLY
                LabDomain.CYBERSECURITY -> BookLabSafetyClass.DEFENSIVE_SANDBOX
                LabDomain.CHEMISTRY -> BookLabSafetyClass.EDUCATIONAL_ONLY
                else -> BookLabSafetyClass.LOW_RISK_SIMULATION
            }
            assertEquals(expectedSafety, registered.safetyClass)
        }
    }

    @Test
    fun everyBookObjectMustHaveAnExplicitInteractiveLabBinding() {
        val item = objectItem()
        val missing = BookLabCoveragePolicy.audit(listOf(item), emptyList(), UniversalLabCatalog.experiments)
        assertEquals(BookLabCoverageState.MISSING_BINDING, missing.single().state)
        assertFalse(BookLabCoveragePolicy.isPublishable(missing.single()))
    }

    @Test
    fun validMatchingLabBindingIsPublishable() {
        val item = objectItem()
        val binding = BookLabBinding(
            item.objectId,
            "physics-ohm",
            setOf(BookLabInteractionMode.ADJUST_PARAMETERS, BookLabInteractionMode.OBSERVE_SIMULATION),
            BookLabSafetyClass.LOW_RISK_SIMULATION
        )
        val result = BookLabCoveragePolicy.audit(listOf(item), listOf(binding), UniversalLabCatalog.experiments).single()
        assertEquals(BookLabCoverageState.READY, result.state)
        assertTrue(BookLabCoveragePolicy.isPublishable(result))
    }

    @Test
    fun rejectsDuplicateOrCrossDomainBindings() {
        val item = objectItem()
        val binding = BookLabBinding(
            item.objectId, "math-area", setOf(BookLabInteractionMode.ADJUST_PARAMETERS),
            BookLabSafetyClass.LOW_RISK_SIMULATION
        )
        val results = BookLabCoveragePolicy.audit(listOf(item), listOf(binding, binding), UniversalLabCatalog.experiments)
        assertEquals(BookLabCoverageState.DUPLICATE_BINDING, results.single().state)
        val mismatch = BookLabCoveragePolicy.audit(listOf(item), listOf(binding), UniversalLabCatalog.experiments)
        assertEquals(BookLabCoverageState.DOMAIN_MISMATCH, mismatch.single().state)
    }

    @Test
    fun specializedFunctionGraphLabPassesDomainCoverageAudit() {
        val item = objectItem("function-graph", LabDomain.MATHEMATICS)
        val binding = BookLabBinding(
            item.objectId, "math-functions",
            setOf(BookLabInteractionMode.ADJUST_PARAMETERS, BookLabInteractionMode.MEASURE_AND_COMPARE),
            BookLabSafetyClass.LOW_RISK_SIMULATION
        )
        assertEquals(
            BookLabCoverageState.READY,
            BookLabCoveragePolicy.audit(listOf(item), listOf(binding), UniversalLabCatalog.experiments).single().state
        )
    }

    @Test
    fun medicineAndCybersecurityRequireDedicatedSafeEnvironments() {
        val medicine = objectItem("anatomy-heart", LabDomain.MEDICINE)
        val medicineBinding = BookLabBinding(
            medicine.objectId, "medicine-vitals", setOf(BookLabInteractionMode.ANNOTATE_PARTS),
            BookLabSafetyClass.LOW_RISK_SIMULATION
        )
        assertEquals(
            BookLabCoverageState.SAFETY_REVIEW_REQUIRED,
            BookLabCoveragePolicy.audit(listOf(medicine), listOf(medicineBinding), UniversalLabCatalog.experiments).single().state
        )
        val cyber = objectItem("network-firewall", LabDomain.CYBERSECURITY)
        val cyberBinding = BookLabBinding(
            cyber.objectId, "cyber-risk", setOf(BookLabInteractionMode.DEFENSIVE_SANDBOX),
            BookLabSafetyClass.DEFENSIVE_SANDBOX
        )
        assertEquals(
            BookLabCoverageState.READY,
            BookLabCoveragePolicy.audit(listOf(cyber), listOf(cyberBinding), UniversalLabCatalog.experiments).single().state
        )
    }

    @Test
    fun reportsBindingsThatDoNotBelongToAnyBookObject() {
        val orphan = BookLabBinding(
            "missing-book-object", "physics-ohm", setOf(BookLabInteractionMode.ADJUST_PARAMETERS),
            BookLabSafetyClass.LOW_RISK_SIMULATION
        )
        val results = BookLabCoveragePolicy.audit(emptyList(), listOf(orphan), UniversalLabCatalog.experiments)
        assertEquals(BookLabCoverageState.ORPHAN_BINDING, results.single().state)
    }

    @Test
    fun rejectsDuplicateBookObjectIdentifiers() {
        val item = objectItem()
        val binding = BookLabBinding(
            item.objectId, "physics-ohm", setOf(BookLabInteractionMode.ADJUST_PARAMETERS),
            BookLabSafetyClass.LOW_RISK_SIMULATION
        )
        val results = BookLabCoveragePolicy.audit(
            listOf(item, item.copy(pageId = "page-13")),
            listOf(binding),
            UniversalLabCatalog.experiments
        )
        assertTrue(results.all { it.state == BookLabCoverageState.DUPLICATE_OBJECT_ID })
    }

    @Test
    fun rejectsUnsafeOrUnverifiableBookObjectReferences() {
        val invalid = objectItem().copy(sourceReference = "http://example.edu/book")
        assertEquals(
            BookLabCoverageState.INVALID_OBJECT,
            BookLabCoveragePolicy.audit(listOf(invalid), emptyList(), UniversalLabCatalog.experiments).single().state
        )
    }
}
