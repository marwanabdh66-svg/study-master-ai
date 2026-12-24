package com.studymaster.ai.learning

/**
 * Deterministic reading state for a downloaded book. Rendering and 3D model
 * interaction are supplied by the UI layer; this class owns safe navigation.
 */
data class InteractiveBookSession(
    val bookId: String,
    val pageCount: Int,
    val currentPageIndex: Int = 0,
    val zoom: Float = 1f,
    val availableModelIds: Set<String> = emptySet(),
    val selectedModelId: String? = null
) {
    fun isValid(): Boolean =
        bookId.isNotBlank() && pageCount > 0 &&
            currentPageIndex in 0 until pageCount &&
            zoom.isFinite() && zoom in MIN_ZOOM..MAX_ZOOM &&
            (selectedModelId == null || selectedModelId in availableModelIds) &&
            availableModelIds.none(String::isBlank)

    fun nextPage(): InteractiveBookSession =
        if (isValid()) copy(currentPageIndex = (currentPageIndex + 1).coerceAtMost(pageCount - 1))
        else this

    fun previousPage(): InteractiveBookSession =
        if (isValid()) copy(currentPageIndex = (currentPageIndex - 1).coerceAtLeast(0))
        else this

    fun zoomIn(): InteractiveBookSession =
        if (isValid()) copy(zoom = (zoom + ZOOM_STEP).coerceAtMost(MAX_ZOOM)) else this

    fun zoomOut(): InteractiveBookSession =
        if (isValid()) copy(zoom = (zoom - ZOOM_STEP).coerceAtLeast(MIN_ZOOM)) else this

    fun selectModel(modelId: String?): InteractiveBookSession =
        if (isValid() && (modelId == null || modelId in availableModelIds))
            copy(selectedModelId = modelId)
        else this

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 3f
        const val ZOOM_STEP = 0.25f
    }
}
