package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoInteractiveBookBuilderTest {
    @Test
    fun createsInteractiveHotspotAndProceduralMeshWhenManifestIsMissing() {
        val result = AutoInteractiveBookBuilder.build(
            bookId = "science-book",
            pageCount = 3,
            existingObjects = emptyMap(),
            existingModels = emptyMap()
        )

        assertEquals(3, result.pageObjects.size)
        assertEquals(3, result.pageModels.size)
        for (page in 0..2) {
            val item = result.pageObjects[page].orEmpty().single()
            assertTrue(item.hasTapRegion)
            assertNotNull(item.modelId)
            assertTrue(item.isValid())
            assertTrue(result.pageModels[page]?.get(item.modelId!!)?.isValid() == true)
        }
    }

    @Test
    fun enrichesLegacyObjectWithoutHotspotOrModel() {
        val legacy = BookLearningObject(
            objectId = "legacy-object",
            bookId = "science-book",
            pageId = "page-1",
            domain = LabDomain.BIOLOGY,
            displayName = "المجهر",
            sourceReference = "https://publisher.example/book/page-1"
        )
        val result = AutoInteractiveBookBuilder.build(
            bookId = "science-book",
            pageCount = 1,
            existingObjects = mapOf(0 to listOf(legacy)),
            existingModels = emptyMap()
        )
        val upgraded = result.pageObjects.getValue(0).single()
        assertTrue(upgraded.hasTapRegion)
        assertNotNull(upgraded.modelId)
        assertTrue(upgraded.isValid())
        assertTrue(result.pageModels.getValue(0).getValue(upgraded.modelId!!).isValid())
    }
}
