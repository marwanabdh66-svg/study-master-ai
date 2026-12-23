package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractiveBookPageTest {
    @Test
    fun pageRequiresStableIdentityAndBoundedContent() {
        val valid = InteractiveBookPage("p-1", "عنوان", "محتوى تعليمي")
        assertTrue(valid.isValid())
        assertFalse(valid.copy(pageId = " ").isValid())
        assertFalse(valid.copy(body = "x".repeat(30_001)).isValid())
    }

    @Test
    fun sessionNavigationAndZoomStayWithinBookBounds() {
        var session = InteractiveBookSession("book-1", 3)
        session = session.previousPage()
        assertEquals(0, session.currentPageIndex)
        session = session.nextPage().nextPage().nextPage()
        assertEquals(2, session.currentPageIndex)
        session = session.zoomIn().zoomIn().zoomIn().zoomIn().zoomIn().zoomIn().zoomIn().zoomIn().zoomIn()
        assertEquals(InteractiveBookSession.MAX_ZOOM, session.zoom)
        assertTrue(session.isValid())
    }
}
