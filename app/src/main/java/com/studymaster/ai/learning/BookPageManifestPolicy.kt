package com.studymaster.ai.learning

/**
 * Validates the page-level manifest before any 3D asset or learning object is
 * rendered. The manifest is supplied by a trusted content layer; this policy
 * prevents cross-book references, out-of-range pages, duplicate IDs and
 * unbounded collections from reaching the reader.
 */
object BookPageManifestPolicy {
    const val MAX_PAGE_OBJECTS = 20_000
    const val MAX_PAGE_MODELS = 1_000
    const val MAX_PAGE_ASSETS = 1_000

    fun isValid(
        bookId: String,
        pageCount: Int,
        pageObjects: Map<Int, List<BookLearningObject>>,
        pageModels: Map<Int, Map<String, ThreeDMesh>>,
        pageAssets: Map<Int, List<ThreeDAssetDescriptor>>
    ): Boolean {
        if (bookId.isBlank() || bookId.length > 200 || pageCount !in 1..100_000) return false
        val validPage: (Int) -> Boolean = { it in 0 until pageCount }
        if (pageObjects.keys.any { !validPage(it) } ||
            pageModels.keys.any { !validPage(it) } ||
            pageAssets.keys.any { !validPage(it) }
        ) return false

        // Count before flattening: a hostile manifest must not force a large
        // temporary collection to be allocated just to discover it exceeds limits.
        var objectCount = 0L
        for (items in pageObjects.values) {
            objectCount += items.size.toLong()
            if (objectCount > MAX_PAGE_OBJECTS) return false
        }
        val objectList = pageObjects.flatMap { (pageIndex, items) ->
            items.map { pageIndex to it }
        }
        if (objectList.any { (_, item) -> !item.isValid() || item.bookId != bookId }) return false
        if (objectList.map { it.second.objectId }.distinct().size != objectList.size) return false

        // A learning object may only reference a model declared on its own PDF page.
        if (objectList.any { (pageIndex, item) ->
                item.modelId != null &&
                    item.modelId !in pageModels[pageIndex].orEmpty() &&
                    item.modelId !in pageAssets[pageIndex].orEmpty().map { it.assetId }
            }
        ) return false

        var modelCount = 0L
        for (modelsOnPage in pageModels.values) {
            modelCount += modelsOnPage.size.toLong()
            if (modelCount > MAX_PAGE_MODELS) return false
            if (modelsOnPage.any { (id, mesh) ->
                    id.isBlank() || id.length > 120 || !mesh.isValid()
                }
            ) return false
        }

        var assetCount = 0L
        for (assetsOnPage in pageAssets.values) {
            assetCount += assetsOnPage.size.toLong()
            if (assetCount > MAX_PAGE_ASSETS) return false
            if (assetsOnPage.any { !it.isWellFormed() } ||
                assetsOnPage.map { it.assetId }.distinct().size != assetsOnPage.size
            ) return false
        }

        return true
    }
}
