package com.studymaster.ai.learning

data class BookPageLabCoverageSummary(
    val readyCount: Int,
    val totalCount: Int
) {
    val pendingCount: Int get() = (totalCount - readyCount).coerceAtLeast(0)
    val isComplete: Boolean get() = totalCount > 0 && readyCount == totalCount
}

object BookPageLabCoverage {
    fun summarize(page: InteractiveBookPage): BookPageLabCoverageSummary {
        if (page.learningObjects.isEmpty()) return BookPageLabCoverageSummary(0, 0)
        val bindings = page.learningObjects.mapNotNull { item ->
            page.labBindings[item.objectId] ?: BookLabBindingResolver.resolve(item)
        }
        val entries = BookLabCoveragePolicy.audit(
            objects = page.learningObjects,
            bindings = bindings,
            experiments = UniversalLabCatalog.experiments
        )
        return BookPageLabCoverageSummary(
            readyCount = entries.count(BookLabCoveragePolicy::isPublishable),
            totalCount = page.learningObjects.size
        )
    }
}
