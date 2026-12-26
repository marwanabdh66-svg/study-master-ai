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
    fun bookPackageRejectsMissingModelReferencesAndDuplicatePageIds() {
        val model = educationalCubeMesh()
        val pages = listOf(InteractiveBookPage("p-1", "عنوان", "محتوى", "cube"))
        assertTrue(InteractiveBookPackagePolicy.isValid("book-1", pages, mapOf("cube" to model)))
        assertFalse(InteractiveBookPackagePolicy.isValid("book-1", pages, emptyMap()))
        assertFalse(InteractiveBookPackagePolicy.isValid("book-1", pages + pages, mapOf("cube" to model)))
    }

    @Test
    fun bookPageCarriesInlineObjectLabAndRejectsCrossPageOrCrossBookObjects() {
        val objectItem = BookLearningObject(
            objectId = "object-circuit-1",
            bookId = "book-1",
            pageId = "p-1",
            domain = LabDomain.PHYSICS,
            displayName = "الدائرة الكهربائية",
            sourceReference = "https://example.edu/books/book-1/p-1"
        )
        val page = InteractiveBookPage("p-1", "الدوائر", "محتوى الدرس", learningObjects = listOf(objectItem))
        assertTrue(InteractiveBookPackagePolicy.isValid("book-1", listOf(page), emptyMap()))
        assertEquals("physics-ohm", BookLabBindingResolver.resolve(objectItem)?.experimentId)
        assertFalse(InteractiveBookPackagePolicy.isValid("book-1", listOf(page.copy(learningObjects = listOf(objectItem.copy(pageId = "p-2")))), emptyMap()))
        assertFalse(InteractiveBookPackagePolicy.isValid("book-2", listOf(page), emptyMap()))
    }

    @Test
    fun lessonObjectModelMustResolveToAnIncludedMesh() {
        val objectItem = BookLearningObject(
            objectId = "object-heart-1",
            bookId = "book-1",
            pageId = "p-1",
            domain = LabDomain.MEDICINE,
            displayName = "القلب",
            sourceReference = "https://example.edu/books/book-1/p-1",
            modelId = "heart-model"
        )
        val page = InteractiveBookPage(
            "p-1", "القلب والدورة الدموية", "شرح القلب",
            learningObjects = listOf(objectItem)
        )
        assertTrue(
            InteractiveBookPackagePolicy.isValid(
                "book-1", listOf(page), mapOf("heart-model" to educationalCubeMesh())
            )
        )
        assertFalse(InteractiveBookPackagePolicy.isValid("book-1", listOf(page), emptyMap()))
        assertFalse(
            InteractiveBookPackagePolicy.isValid(
                "book-1", listOf(page), mapOf("different-model" to educationalCubeMesh())
            )
        )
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
