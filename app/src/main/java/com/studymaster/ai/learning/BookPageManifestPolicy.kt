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

        val objects = pageObjects.values.sumOf { it.size }
        if (objects > MAX_PAGE_OBJECTS) return false
        val objectList = pageObjects.flatMap { (pageIndex, items) ->
            items.map { pageIndex to it }
        }
        if (objectList.any { (_, item) -> !item.isValid() || item.bookId != bookId }) return false
        if (objectList.map { it.second.objectId }.distinct().size != objectList.size) return false
        // A learning object may only reference a model declared on its own PDF page.
        if (objectList.any { (pageIndex, item) ->
                item.modelId != null && item.modelId !in pageModels[pageIndex].orEmpty()
            }
        ) return false

        val models = pageModels.values.flatMap { it.entries }
        if (models.size > MAX_PAGE_MODELS ||
            models.any { it.key.isBlank() || it.key.length > 120 || !it.value.isValid() }
        ) return false

        val assets = pageAssets.values.flatten()
        if (assets.size > MAX_PAGE_ASSETS || assets.any { !it.isWellFormed() }) return false
        if (pageAssets.values.any { page ->
                page.map { it.assetId }.distinct().size != page.size
            }
        ) return false

        return true
    }
}
