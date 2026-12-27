package com.studymaster.ai.learning

/**
 * Builds safe, local-only interactive cards when a page has no authored hotspots.
 * These are explicitly identified as generic learning aids, not as extracted
 * facts or scientifically accurate models of the page content.
 */
data class AutoInteractiveBookContent(
    val pageObjects: Map<Int, List<BookLearningObject>>,
    val pageModels: Map<Int, Map<String, ThreeDMesh>>
)

object AutoInteractiveBookBuilder {
    private const val MAX_AUTOMATIC_PAGES = 10_000

    fun build(
        bookId: String,
        pageCount: Int,
        existingObjects: Map<Int, List<BookLearningObject>>,
        existingModels: Map<Int, Map<String, ThreeDMesh>>,
        existingAssets: Map<Int, List<ThreeDAssetDescriptor>> = emptyMap()
    ): AutoInteractiveBookContent {
        if (bookId.isBlank() || pageCount !in 1..MAX_AUTOMATIC_PAGES) {
            return AutoInteractiveBookContent(existingObjects, existingModels)
        }
        val objects = existingObjects.mapValues { it.value.toMutableList() }.toMutableMap()
        val models = existingModels.mapValues { it.value.toMutableMap() }.toMutableMap()
        for (page in 0 until pageCount) {
            val existing = objects[page].orEmpty()
            if (existing.isEmpty()) {
                val modelId = "auto-card-$page"
                val item = BookLearningObject(
                    objectId = "auto-object-$page",
                    bookId = bookId,
                    pageId = "page-${page + 1}",
                    domain = LabDomain.GENERAL_SCIENCE,
                    displayName = "استكشف فكرة الصفحة",
                    sourceReference = "https://study-master-ai.local/auto-generated",
                    modelId = modelId,
                    hotspotLeft = 0.70f,
                    hotspotTop = 0.78f,
                    hotspotWidth = 0.27f,
                    hotspotHeight = 0.12f,
                    descriptionAr = "بطاقة تعليمية ثلاثية الأبعاد عامة للتفاعل والتدوير. هذا النموذج توضيحي وليس تمثيلاً علمياً مؤكداً لمحتوى الصفحة."
                )
                if (item.isValid()) {
                    objects[page] = mutableListOf(item)
                    models[page] = (models[page] ?: mutableMapOf()) + (modelId to createFallbackMesh())
                }
                continue
            }

            val pageAssets = existingAssets[page].orEmpty().map { it.assetId }.toSet()
            val enriched = existing.mapIndexed { index, original ->
                val modelId = original.modelId ?: "auto-card-$page-$index"
                val left = if (original.hasTapRegion) original.hotspotLeft!! else 0.06f + (index % 3) * 0.31f
                val top = if (original.hasTapRegion) original.hotspotTop!! else 0.78f
                val width = if (original.hasTapRegion) original.hotspotWidth!! else 0.28f
                val height = if (original.hasTapRegion) original.hotspotHeight!! else 0.12f
                val updated = original.copy(
                    modelId = modelId,
                    hotspotLeft = left,
                    hotspotTop = top,
                    hotspotWidth = width,
                    hotspotHeight = height,
                    descriptionAr = original.descriptionAr.ifBlank {
                        "نموذج تعليمي افتراضي للتفاعل والتدوير. راجع شرح الدرس للتأكد من مطابقة النموذج للمعلومة العلمية."
                    }
                )
                if (updated.isValid() && modelId !in pageAssets && modelId !in models[page].orEmpty()) {
                    models[page] = (models[page] ?: mutableMapOf()) + (modelId to createFallbackMesh())
                }
                updated
            }
            objects[page] = enriched.toMutableList()
        }
        return AutoInteractiveBookContent(
            pageObjects = objects.mapValues { it.value.toList() },
            pageModels = models.mapValues { it.value.toMap() }
        )
    }

    private fun createFallbackMesh(): ThreeDMesh {
        val vertices = listOf(
            MeshVertex(0f, 1f, 0f),
            MeshVertex(-0.9f, -0.7f, 0.75f),
            MeshVertex(0.9f, -0.7f, 0.75f),
            MeshVertex(0f, -0.7f, -0.9f)
        )
        val triangles = listOf(
            MeshTriangle(0, 1, 2),
            MeshTriangle(0, 2, 3),
            MeshTriangle(0, 3, 1),
            MeshTriangle(1, 3, 2)
        )
        return ThreeDMesh(
            vertices = vertices,
            edges = listOf(
                MeshEdge(0, 1), MeshEdge(0, 2), MeshEdge(0, 3),
                MeshEdge(1, 2), MeshEdge(2, 3), MeshEdge(3, 1)
            ),
            triangles = triangles,
            parts = listOf(
                MeshPart(
                    partId = "learning-card",
                    displayName = "النموذج التعليمي",
                    explanation = "مجسم هندسي افتراضي للتدرب على التدوير والتكبير وفحص نموذج ثلاثي الأبعاد.",
                    triangleIndices = triangles.indices.toList()
                )
            )
        )
    }
}
