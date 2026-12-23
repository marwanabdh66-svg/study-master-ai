package com.studymaster.ai.learning

data class StudyAchievement(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val requirement: Int,
    val progress: Int,
    val unlocked: Boolean
)

object StudyAchievementCatalog {
    fun evaluate(completedTasks: Int, experience: Int): List<StudyAchievement> {
        val safeTasks = completedTasks.coerceAtLeast(0)
        val safeExperience = experience.coerceAtLeast(0)
        return listOf(
            taskAchievement("first_task", "أول إنجاز", "أكمل أول مهمة دراسية", 1, safeTasks),
            taskAchievement("five_tasks", "همة متواصلة", "أكمل خمس مهام دراسية", 5, safeTasks),
            taskAchievement("ten_tasks", "صانع الإنجاز", "أكمل عشر مهام دراسية", 10, safeTasks),
            xpAchievement("xp_30", "بداية النمو", "اجمع 30 نقطة خبرة", 30, safeExperience),
            xpAchievement("xp_100", "باحث نشيط", "اجمع 100 نقطة خبرة", 100, safeExperience),
            xpAchievement("xp_250", "قمة الاجتهاد", "اجمع 250 نقطة خبرة", 250, safeExperience)
        )
    }

    private fun taskAchievement(id: String, title: String, description: String, target: Int, value: Int) =
        StudyAchievement(id, title, description, target, value.coerceAtMost(target), value >= target)

    private fun xpAchievement(id: String, title: String, description: String, target: Int, value: Int) =
        StudyAchievement(id, title, description, target, value.coerceAtMost(target), value >= target)
}
