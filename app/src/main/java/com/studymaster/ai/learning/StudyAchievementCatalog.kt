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
    fun evaluate(
        completedTasks: Int,
        experience: Int,
        completedSubjects: Int = 0,
        dailyStreak: Int = 0
    ): List<StudyAchievement> {
        val safeTasks = completedTasks.coerceAtLeast(0)
        val safeExperience = experience.coerceAtLeast(0)
        val safeSubjects = completedSubjects.coerceAtLeast(0)
        val safeStreak = dailyStreak.coerceAtLeast(0)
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
            taskAchievement("ten_subjects", "موسوعة المعرفة", "أنجز مهاماً في عشر مواد مختلفة", 10, safeSubjects),
            xpAchievement("xp_30", "بداية النمو", "اجمع 30 نقطة خبرة", 30, safeExperience),
            xpAchievement("xp_100", "باحث نشيط", "اجمع 100 نقطة خبرة", 100, safeExperience),
            xpAchievement("xp_250", "قمة الاجتهاد", "اجمع 250 نقطة خبرة", 250, safeExperience),
            xpAchievement("xp_500", "نجم التعلم", "اجمع 500 نقطة خبرة", 500, safeExperience),
            xpAchievement("xp_1000", "قمة التميز", "اجمع 1000 نقطة خبرة", 1000, safeExperience),
            xpAchievement("xp_2500", "أسطورة التعلم", "اجمع 2500 نقطة خبرة", 2500, safeExperience),
            taskAchievement("streak_3", "ثلاثة أيام من الالتزام", "حافظ على مكافأة التعلم ثلاثة أيام متتالية", 3, safeStreak),
            taskAchievement("streak_7", "أسبوع من الاجتهاد", "حافظ على مكافأة التعلم سبعة أيام متتالية", 7, safeStreak),
            taskAchievement("streak_30", "شهر من المثابرة", "حافظ على مكافأة التعلم ثلاثين يوماً متتالياً", 30, safeStreak)
        )
    }

    private fun taskAchievement(id: String, title: String, description: String, target: Int, value: Int) =
        StudyAchievement(id, title, description, target, value.coerceAtMost(target), value >= target)

    private fun xpAchievement(id: String, title: String, description: String, target: Int, value: Int) =
        StudyAchievement(id, title, description, target, value.coerceAtMost(target), value >= target)
}
