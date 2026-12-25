package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookLabBindingResolverTest {
    private fun item(name: String, domain: LabDomain) = BookLearningObject(
        objectId = "book-object-22",
        bookId = "sample-book",
        pageId = "page-22",
        domain = domain,
        displayName = name,
        sourceReference = "https://example.edu/books/sample/page-22"
    )

    @Test
    fun resolvesRecognizedObjectsToDomainMatchingExperiments() {
        assertEquals("math-functions", BookLabBindingResolver.resolve(item("الدوال البيانية", LabDomain.MATHEMATICS))?.experimentId)
        assertEquals("math-area", BookLabBindingResolver.resolve(item("مساحة المستطيل", LabDomain.MATHEMATICS))?.experimentId)
        assertEquals("physics-ohm", BookLabBindingResolver.resolve(item("الدائرة الكهربائية", LabDomain.PHYSICS))?.experimentId)
        assertEquals("chemistry-molarity", BookLabBindingResolver.resolve(item("التركيز المولاري", LabDomain.CHEMISTRY))?.experimentId)
        assertEquals("chemistry-reaction", BookLabBindingResolver.resolve(item("التفاعلات الكيميائية", LabDomain.CHEMISTRY))?.experimentId)
        assertEquals("biology-genetics", BookLabBindingResolver.resolve(item("الوراثة", LabDomain.BIOLOGY))?.experimentId)
        assertEquals("biology-cell", BookLabBindingResolver.resolve(item("الخلية النباتية", LabDomain.BIOLOGY))?.experimentId)
        assertEquals("medicine-heart-rate", BookLabBindingResolver.resolve(item("القلب البشري", LabDomain.MEDICINE))?.experimentId)
        assertEquals("engineering-gears", BookLabBindingResolver.resolve(item("التروس", LabDomain.ENGINEERING))?.experimentId)
        assertEquals("engineering-motor", BookLabBindingResolver.resolve(item("المحرك", LabDomain.ENGINEERING))?.experimentId)
        assertEquals("engineering-bridge", BookLabBindingResolver.resolve(item("الجسر", LabDomain.ENGINEERING))?.experimentId)
        assertEquals("computer-algorithm", BookLabBindingResolver.resolve(item("خوارزمية الفرز", LabDomain.COMPUTER_SCIENCE))?.experimentId)
        assertEquals("astronomy-orbit", BookLabBindingResolver.resolve(item("مدار الكوكب", LabDomain.ASTRONOMY))?.experimentId)
        assertEquals("geography-map-scale", BookLabBindingResolver.resolve(item("مقياس رسم الخريطة", LabDomain.GEOGRAPHY))?.experimentId)
        assertEquals("economics-simple-interest", BookLabBindingResolver.resolve(item("الفائدة البسيطة", LabDomain.ECONOMICS))?.experimentId)
        assertEquals("cyber-risk", BookLabBindingResolver.resolve(item("مخاطر الحماية", LabDomain.CYBERSECURITY))?.experimentId)
    }

    @Test
    fun everyAutomaticResolverTargetExistsInTheUniversalLabCatalog() {
        val samples = listOf(
            item("الدوال البيانية", LabDomain.MATHEMATICS),
            item("مساحة المستطيل", LabDomain.MATHEMATICS),
            item("الدائرة الكهربائية", LabDomain.PHYSICS),
            item("السرعة", LabDomain.PHYSICS),
            item("القوة", LabDomain.PHYSICS),
            item("الطاقة", LabDomain.PHYSICS),
            item("التركيز المولاري", LabDomain.CHEMISTRY),
            item("التفاعلات الكيميائية", LabDomain.CHEMISTRY),
            item("الخلية النباتية", LabDomain.BIOLOGY),
            item("الوراثة", LabDomain.BIOLOGY),
            item("القلب البشري", LabDomain.MEDICINE),
            item("معدل تدفق", LabDomain.MEDICINE),
            item("الجسر", LabDomain.ENGINEERING),
            item("المحرك", LabDomain.ENGINEERING),
            item("التروس", LabDomain.ENGINEERING),
            item("الرافعة", LabDomain.ENGINEERING),
            item("خوارزمية الفرز", LabDomain.COMPUTER_SCIENCE),
            item("مدار الكوكب", LabDomain.ASTRONOMY),
            item("مقياس رسم الخريطة", LabDomain.GEOGRAPHY),
            item("الفائدة البسيطة", LabDomain.ECONOMICS),
            item("مخاطر الشبكة", LabDomain.CYBERSECURITY),
            item("فرضية علمية", LabDomain.GENERAL_SCIENCE)
        )
        val catalogIds = UniversalLabCatalog.experiments.map { it.id }.toSet()
        samples.forEach { sample ->
            val resolved = BookLabBindingResolver.resolve(sample)
            assertTrue("unmapped expected sample: ${sample.displayName}", resolved != null)
            assertTrue("missing catalog experiment: ${resolved!!.experimentId}", resolved.experimentId in catalogIds)
        }
    }

    @Test
    fun circuitBookObjectsExposeConnectAndDisconnectInteractions() {
        val binding = BookLabBindingResolver.resolve(item("الدائرة الكهربائية", LabDomain.PHYSICS))
        assertEquals("physics-ohm", binding?.experimentId)
        assertTrue(binding!!.interactionModes.contains(BookLabInteractionMode.CONNECT_COMPONENTS))
        assertTrue(binding.interactionModes.contains(BookLabInteractionMode.DISCONNECT_COMPONENTS))
        assertTrue(binding.interactionModes.contains(BookLabInteractionMode.MEASURE_AND_COMPARE))
    }

    @Test
    fun leavesAmbiguousObjectsPendingInsteadOfInventingAnUnrelatedLab() {
        assertNull(BookLabBindingResolver.resolve(item("التشفير", LabDomain.CYBERSECURITY)))
    }

    @Test
    fun generalScienceOnlyMapsRecognizedScientificMethodConcepts() {
        assertEquals(
            "general-scientific-method",
            BookLabBindingResolver.resolve(item("الفرضية والمتغير المستقل", LabDomain.GENERAL_SCIENCE))?.experimentId
        )
        assertNull(BookLabBindingResolver.resolve(item("موضوع علمي غير محدد", LabDomain.GENERAL_SCIENCE)))
    }

    @Test
    fun appliesDedicatedSafetyClasses() {
        assertEquals(
            BookLabSafetyClass.CLINICAL_EDUCATION_ONLY,
            BookLabBindingResolver.resolve(item("معدل تدفق", LabDomain.MEDICINE))?.safetyClass
        )
        assertEquals(
            BookLabSafetyClass.DEFENSIVE_SANDBOX,
            BookLabBindingResolver.resolve(item("مخاطر الشبكة", LabDomain.CYBERSECURITY))?.safetyClass
        )
    }
}
