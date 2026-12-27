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
    fun evaluate(completedTasks: Int, completedSubjects: Int = 0): List<StudyAchievement> {
        val safeTasks = completedTasks.coerceAtLeast(0)
        val safeSubjects = completedSubjects.coerceAtLeast(0)
        return listOf(
            taskAchievement("first_task", "أول إنجاز", "أكمل أول مهمة دراسية", 1, safeTasks),
            taskAchievement("five_tasks", "همة متواصلة", "أكمل خمس مهام دراسية", 5, safeTasks),
            taskAchievement("ten_tasks", "صانع الإنجاز", "أكمل عشر مهام دراسية", 10, safeTasks),
            taskAchievement("twenty_tasks", "بطل الالتزام", "أكمل عشرين مهمة دراسية", 20, safeTasks),
            taskAchievement("fifty_tasks", "أسطورة الاجتهاد", "أكمل خمسين مهمة دراسية", 50, safeTasks),
            taskAchievement("hundred_tasks", "قائد الإنجاز", "أكمل مئة مهمة دراسية", 100, safeTasks),
            taskAchievement("two_subjects", "متعدد المعرفة", "أنجز مهاماً في مادتين مختلفتين", 2, safeSubjects),
            taskAchievement("four_subjects", "رحابة العلم", "أنجز مهاماً في أربع مواد مختلفة", 4, safeSubjects),
            taskAchievement("six_subjects", "مستكشف العلوم", "أنجز مهاماً في ست مواد مختلفة", 6, safeSubjects),
            taskAchievement("ten_subjects", "موسوعة المعرفة", "أنجز مهاماً في عشر مواد مختلفة", 10, safeSubjects)
        )
    }

    private fun taskAchievement(id: String, title: String, description: String, target: Int, value: Int) =
        StudyAchievement(id, title, description, target, value.coerceAtMost(target), value >= target)
}
