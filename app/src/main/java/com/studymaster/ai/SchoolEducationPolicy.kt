package com.studymaster.ai

/**
 * The current app release is school-only. Keep this policy centralized so
 * future university support can be added without exposing it in this release.
 */
object SchoolEducationPolicy {
    private val supportedStages = listOf("basic", "secondary")

    fun isSchoolStage(stage: String): Boolean = stage in supportedStages

    fun visibleStages(availableStages: Iterable<String>): List<String> {
        val available = availableStages.toSet()
        return supportedStages.filter { it in available }
    }
}
