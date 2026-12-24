package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractiveBookSessionTest {
    @Test
    fun pageNavigationStaysWithinBookBoundaries() {
        val first = InteractiveBookSession("book-1", 3)
        assertTrue(first.isValid())
        assertEquals(0, first.previousPage().currentPageIndex)
        assertEquals(1, first.nextPage().currentPageIndex)
        assertEquals(2, first.nextPage().nextPage().nextPage().currentPageIndex)
    }

    @Test
    fun zoomIsBoundedAndUsesStableSteps() {
        val session = InteractiveBookSession("book-1", 2)
        assertEquals(1.25f, session.zoomIn().zoom, 0.001f)
        assertEquals(1f, session.zoomOut().zoom, 0.001f)
        assertEquals(3f, generateSequence(session) { it.zoomIn() }.take(20).last().zoom, 0.001f)
    }

    @Test
    fun onlyModelsBelongingToTheBookCanBeSelected() {
        val session = InteractiveBookSession(
            bookId = "book-3",
            pageCount = 10,
            availableModelIds = setOf("cell-model", "heart-model")
        )
        assertEquals("cell-model", session.selectModel("cell-model").selectedModelId)
        assertEquals(null, session.selectModel("unknown").selectedModelId)
        assertEquals(null, session.selectModel(null).selectedModelId)
    }

    @Test
    fun invalidBookSessionIsRejectedByItsOperations() {
        val invalid = InteractiveBookSession(" ", 0)
        assertFalse(invalid.isValid())
        assertEquals(invalid, invalid.nextPage())
        assertEquals(invalid, invalid.zoomIn())
    }
}
