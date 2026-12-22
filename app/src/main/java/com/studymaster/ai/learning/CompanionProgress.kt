package com.studymaster.ai.learning

enum class CompanionStage(val titleAr: String, val emoji: String, val minimumXp: Int) {
    EGG("البداية", "🥚", 0),
    HATCHLING("رفيق صغير", "🐣", 30),
    EXPLORER("مستكشف", "🐥", 100),
    SCHOLAR("رفيق مجتهد", "🦉", 250),
    MASTER("خبير المعرفة", "🦅", 500)
}

data class CompanionProgress(
    val experience: Int,
    val stage: CompanionStage,
    val nextStage: CompanionStage?,
    val progressToNext: Float
)

object CompanionProgression {
    fun fromExperience(experience: Int): CompanionProgress {
        val safeXp = experience.coerceAtLeast(0)
        val stages = CompanionStage.values()
        val current = stages.last { safeXp >= it.minimumXp }
        val next = stages.firstOrNull { it.minimumXp > safeXp }
        val progress = if (next == null) 1f else {
            val span = next.minimumXp - current.minimumXp
            ((safeXp - current.minimumXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        return CompanionProgress(safeXp, current, next, progress)
    }
}
