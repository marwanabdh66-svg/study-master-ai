package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookPageManifestPolicyTest {
    private fun item(id: String = "object-01", bookId: String = "book-01") =
        BookLearningObject(
            objectId = id,
            bookId = bookId,
            pageId = "page-1",
            domain = LabDomain.PHYSICS,
            displayName = "الدائرة الكهربائية",
            sourceReference = "https://publisher.example/book/page-1"
        )

    private fun mesh() = educationalCubeMesh()

    private fun asset(id: String = "model-001") = ThreeDAssetDescriptor(
        assetId = id,
        title = "نموذج تعليمي",
        sourceUrl = "https://models.example.edu/$id.glb",
        publisher = "ناشر تعليمي",
        format = ThreeDAssetFormat.GLB,
        fileSizeBytes = 128,
        sha256 = "a".repeat(64),
        rights = ThreeDAssetRights.CC_BY,
        verification = ThreeDAssetVerification.SOURCE_CHECKED
    )

    @Test
    fun acceptsBoundedManifestForOneBook() {
        assertTrue(
            BookPageManifestPolicy.isValid(
                "book-01", 10,
                mapOf(0 to listOf(item())),
                mapOf(0 to mapOf("cube" to mesh())),
                mapOf(0 to listOf(asset()))
            )
        )
    }

    @Test
    fun rejectsCrossBookObjectsAndOutOfRangePages() {
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to listOf(item(bookId = "book-02"))),
                emptyMap(), emptyMap()
            )
        )
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, emptyMap(), mapOf(10 to mapOf("cube" to mesh())), emptyMap()
            )
        )
    }

    @Test
    fun rejectsDuplicateObjectAndAssetIds() {
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to listOf(item(), item())),
                emptyMap(), emptyMap()
            )
        )
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, emptyMap(), emptyMap(),
                mapOf(0 to listOf(asset(), asset()))
            )
        )
        assertTrue(
            BookPageManifestPolicy.isValid(
                "book-01", 10, emptyMap(), emptyMap(),
                mapOf(0 to listOf(asset()), 1 to listOf(asset()))
            )
        )
    }

    @Test
    fun rejectsMissingOrCrossPageModelReferencesOnLearningObjects() {
        val objectWithModel = item().copy(modelId = "model-cube")
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to listOf(objectWithModel)),
                emptyMap(), emptyMap()
            )
        )
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to listOf(objectWithModel)),
                mapOf(1 to mapOf("model-cube" to mesh())), emptyMap()
            )
        )
        assertTrue(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to listOf(objectWithModel)),
                mapOf(0 to mapOf("model-cube" to mesh())), emptyMap()
            )
        )
    }

    @Test
    fun rejectsMalformedAssetsAndUnboundedManifest() {
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, emptyMap(), emptyMap(),
                mapOf(0 to listOf(asset().copy(sha256 = "bad")))
            )
        )
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to List(BookPageManifestPolicy.MAX_PAGE_OBJECTS + 1) { item("object-$it") }),
                emptyMap(), emptyMap()
            )
        )
    }

    @Test
    fun acceptsNormalizedHotspotAndRejectsPartialOrOutOfBoundsRegions() {
        val positioned = item().copy(
            hotspotLeft = 0.12f,
            hotspotTop = 0.18f,
            hotspotWidth = 0.34f,
            hotspotHeight = 0.22f
        )
        assertTrue(positioned.hasTapRegion)
        assertTrue(
            BookPageManifestPolicy.isValid(
                "book-01", 10, mapOf(0 to listOf(positioned)), emptyMap(), emptyMap()
            )
        )

        val partial = item().copy(hotspotLeft = 0.12f)
        val outsidePage = item().copy(
            hotspotLeft = 0.8f, hotspotTop = 0.1f,
            hotspotWidth = 0.3f, hotspotHeight = 0.2f
        )
        assertFalse(partial.isValid())
        assertFalse(outsidePage.isValid())
        assertFalse(partial.hasTapRegion)
    }

    @Test
    fun rejectsInvalidIdentityAndPageCount() {
        assertFalse(BookPageManifestPolicy.isValid("", 10, emptyMap(), emptyMap(), emptyMap()))
        assertFalse(BookPageManifestPolicy.isValid("book-01", 0, emptyMap(), emptyMap(), emptyMap()))
    }

    @Test
    fun rejectsModelAndAssetCountsAboveManifestLimitsAcrossPages() {
        val tooManyModels = (0..BookPageManifestPolicy.MAX_PAGE_MODELS).associateWith { page ->
            mapOf("model-$page" to mesh())
        }
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", BookPageManifestPolicy.MAX_PAGE_MODELS + 1,
                emptyMap(), tooManyModels, emptyMap()
            )
        )

        val tooManyAssets = (0..BookPageManifestPolicy.MAX_PAGE_ASSETS).associate { page ->
            page to listOf(asset("asset-$page"))
        }
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", BookPageManifestPolicy.MAX_PAGE_ASSETS + 1,
                emptyMap(), emptyMap(), tooManyAssets
            )
        )
    }


    @Test
    fun acceptsLearningObjectReferenceToVerifiedImportableAssetOnSamePage() {
        val learningObject = item().copy(modelId = "asset-001")
        assertTrue(
            BookPageManifestPolicy.isValid(
                "book-01", 10,
                mapOf(0 to listOf(learningObject)),
                emptyMap(),
                mapOf(0 to listOf(asset("asset-001")))
            )
        )
    }

    @Test
    fun rejectsLearningObjectReferenceToAssetDeclaredOnAnotherPage() {
        val learningObject = item().copy(modelId = "asset-001")
        assertFalse(
            BookPageManifestPolicy.isValid(
                "book-01", 10,
                mapOf(0 to listOf(learningObject)),
                emptyMap(),
                mapOf(1 to listOf(asset("asset-001")))
            )
        )
    }

}
