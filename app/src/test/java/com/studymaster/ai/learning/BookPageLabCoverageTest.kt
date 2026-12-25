package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookPageLabCoverageTest {
    private fun item(id: String, name: String, domain: LabDomain) = BookLearningObject(
        objectId = id,
        bookId = "book-1",
        pageId = "page-1",
        domain = domain,
        displayName = name,
        sourceReference = "https://example.edu/book-1/page-1"
    )

    @Test
    fun countsKnownAndPendingBookObjectLabsSeparately() {
        val page = InteractiveBookPage(
            pageId = "page-1",
            title = "درس",
            body = "محتوى",
            learningObjects = listOf(
                item("object-1", "الدائرة الكهربائية", LabDomain.PHYSICS),
                item("object-2", "التشفير", LabDomain.CYBERSECURITY)
            )
        )
        val summary = BookPageLabCoverage.summarize(page)
        assertEquals(1, summary.readyCount)
        assertEquals(2, summary.totalCount)
        assertEquals(1, summary.pendingCount)
        assertFalse(summary.isComplete)
    }

    @Test
    fun unknownGeneralScienceConceptDoesNotAppearAsAReadyLab() {
        val page = InteractiveBookPage(
            pageId = "page-1",
            title = "درس",
            body = "محتوى",
            learningObjects = listOf(
                item("object-1", "موضوع علمي غير محدد", LabDomain.GENERAL_SCIENCE)
            )
        )
        val summary = BookPageLabCoverage.summarize(page)
        assertEquals(0, summary.readyCount)
        assertEquals(1, summary.pendingCount)
        assertFalse(summary.isComplete)
    }

    @Test
    fun reportsCompleteWhenEveryObjectHasMatchingSpecialistLab() {
        val page = InteractiveBookPage(
            pageId = "page-1",
            title = "درس",
            body = "محتوى",
            learningObjects = listOf(
                item("object-1", "الدائرة الكهربائية", LabDomain.PHYSICS),
                item("object-2", "الخلية النباتية", LabDomain.BIOLOGY)
            )
        )
        val summary = BookPageLabCoverage.summarize(page)
        assertEquals(2, summary.readyCount)
        assertTrue(summary.isComplete)
    }
}
