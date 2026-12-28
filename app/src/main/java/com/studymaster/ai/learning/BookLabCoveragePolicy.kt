package com.studymaster.ai.learning

enum class BookLabInteractionMode {
    ROTATE_3D, ZOOM_3D, ADJUST_PARAMETERS, CONNECT_COMPONENTS, DISCONNECT_COMPONENTS,
    OBSERVE_SIMULATION, ANNOTATE_PARTS, RUN_VIRTUAL_SCENARIO, STEP_BY_STEP_PRACTICE,
    MEASURE_AND_COMPARE, DEFENSIVE_SANDBOX
}

enum class BookLabSafetyClass {
    LOW_RISK_SIMULATION, EDUCATIONAL_ONLY, CLINICAL_EDUCATION_ONLY, DEFENSIVE_SANDBOX
}

data class BookLearningObject(
    val objectId: String,
    val bookId: String,
    val pageId: String,
    val domain: LabDomain,
    val displayName: String,
    val sourceReference: String,
    val modelId: String? = null,
    val hotspotLeft: Float? = null,
    val hotspotTop: Float? = null,
    val hotspotWidth: Float? = null,
    val hotspotHeight: Float? = null,
    val descriptionAr: String = "",
    val initialRotationX: Float = -0.35f,
    val initialRotationY: Float = 0.55f,
    val initialRotationZ: Float = 0f,
    val initialZoom: Float = 1f
) {
    val hasTapRegion: Boolean
        get() = listOf(hotspotLeft, hotspotTop, hotspotWidth, hotspotHeight).all { it != null }

    fun isValid(): Boolean {
        val left = hotspotLeft
        val top = hotspotTop
        val width = hotspotWidth
        val height = hotspotHeight
        val hotspotValues = listOf(left, top, width, height)
        val hotspotCount = hotspotValues.count { it != null }
        val hotspotValid = if (hotspotCount == 0) true else
            left != null && top != null && width != null && height != null &&
                left.isFinite() && top.isFinite() && width.isFinite() && height.isFinite() &&
                left >= 0f && top >= 0f && width > 0f && height > 0f &&
                left + width <= 1f && top + height <= 1f
        return objectId.matches(Regex("[a-zA-Z0-9_-]{2,100}")) &&
            bookId.isNotBlank() && bookId.length <= 160 &&
            pageId.isNotBlank() && pageId.length <= 160 &&
            displayName.isNotBlank() && displayName.length <= 200 &&
            descriptionAr.length <= 2_000 &&
            listOf(initialRotationX, initialRotationY, initialRotationZ, initialZoom).all(Float::isFinite) &&
            initialRotationX in -1.5f..1.5f && initialRotationY in -6.3f..6.3f &&
            initialRotationZ in -6.3f..6.3f && initialZoom in 0.5f..5f &&
            sourceReference.length <= 2_048 &&
            hotspotValid &&
            runCatching { java.net.URI(sourceReference) }.getOrNull()?.let {
                it.scheme.equals("https", true) && !it.host.isNullOrBlank() &&
                    it.userInfo == null && it.fragment == null && it.port in listOf(-1, 443)
            } == true
    }
}

data class BookLabBinding(
    val objectId: String,
    val experimentId: String,
    val interactionModes: Set<BookLabInteractionMode>,
    val safetyClass: BookLabSafetyClass
) {
    fun isValid(): Boolean = objectId.isNotBlank() && experimentId.isNotBlank() &&
        interactionModes.isNotEmpty()
}

enum class BookLabCoverageState {
    READY, MISSING_BINDING, DUPLICATE_BINDING, DUPLICATE_OBJECT_ID, INVALID_OBJECT, INVALID_EXPERIMENT,
    DOMAIN_MISMATCH, MISSING_INTERACTION, SAFETY_REVIEW_REQUIRED, ORPHAN_BINDING
}

data class BookLabCoverageEntry(val objectId: String, val state: BookLabCoverageState)

object BookLabCoveragePolicy {
    fun audit(
        objects: List<BookLearningObject>,
        bindings: List<BookLabBinding>,
        experiments: List<LabExperimentSpec>,
        specializedLabs: List<BookSpecializedLabSpec> = BookSpecializedLabCatalog.specs
    ): List<BookLabCoverageEntry> {
        val experimentById = experiments.associateBy { it.id }
        val specializedById = specializedLabs.filter(BookSpecializedLabSpec::isValid).associateBy { it.id }
        val objectEntries = objects.map { item ->
            val matches = bindings.filter { it.objectId == item.objectId }
            val binding = matches.singleOrNull()
            val state = when {
                !item.isValid() -> BookLabCoverageState.INVALID_OBJECT
                objects.count { it.objectId == item.objectId } > 1 -> BookLabCoverageState.DUPLICATE_OBJECT_ID
                matches.isEmpty() -> BookLabCoverageState.MISSING_BINDING
                matches.size > 1 -> BookLabCoverageState.DUPLICATE_BINDING
                binding == null || !binding.isValid() -> BookLabCoverageState.MISSING_INTERACTION
                experimentById[binding.experimentId] == null && specializedById[binding.experimentId] == null -> BookLabCoverageState.INVALID_EXPERIMENT
                (experimentById[binding.experimentId]?.domain ?: specializedById[binding.experimentId]?.domain) != item.domain -> BookLabCoverageState.DOMAIN_MISMATCH
                !hasRequiredSafety(item.domain, binding.safetyClass) -> BookLabCoverageState.SAFETY_REVIEW_REQUIRED
                specializedById[binding.experimentId]?.let { it.safetyClass != binding.safetyClass } == true -> BookLabCoverageState.SAFETY_REVIEW_REQUIRED
                else -> BookLabCoverageState.READY
            }
            BookLabCoverageEntry(item.objectId, state)
        }
        val knownObjectIds = objects.map { it.objectId }.toSet()
        val orphanEntries = bindings.filter { it.objectId !in knownObjectIds }
            .map { BookLabCoverageEntry(it.objectId, BookLabCoverageState.ORPHAN_BINDING) }
        return objectEntries + orphanEntries
    }

    fun isPublishable(entry: BookLabCoverageEntry): Boolean = entry.state == BookLabCoverageState.READY

    private fun hasRequiredSafety(domain: LabDomain, safety: BookLabSafetyClass): Boolean =
        when (domain) {
            LabDomain.MEDICINE -> safety == BookLabSafetyClass.CLINICAL_EDUCATION_ONLY
            LabDomain.CYBERSECURITY -> safety == BookLabSafetyClass.DEFENSIVE_SANDBOX
            LabDomain.CHEMISTRY -> safety == BookLabSafetyClass.EDUCATIONAL_ONLY
            else -> safety == BookLabSafetyClass.LOW_RISK_SIMULATION ||
                safety == BookLabSafetyClass.EDUCATIONAL_ONLY
        }
}
