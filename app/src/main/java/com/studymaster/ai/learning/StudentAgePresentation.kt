package com.studymaster.ai.learning

data class StudentAgePresentation(
    val modeId: String,
    val greeting: String,
    val learningHint: String,
    val usesPlayfulLanguage: Boolean,
    val mascotEmoji: String,
    val heroEmoji: String,
    val rewardEmoji: String,
    val illustrationStyle: String
)

object StudentAgePresentationResolver {
    fun resolve(ageText: String): StudentAgePresentation {
        val age = ageText.toIntOrNull()
        return when {
            age == null || age !in 4..100 -> StudentAgePresentation(
                modeId = "GENERAL",
                greeting = "أهلاً بك في رحلتك التعليمية",
                learningHint = "تعلم خطوة بخطوة وبالطريقة التي تناسبك.",
                usesPlayfulLanguage = false,
                mascotEmoji = "🎓",
                heroEmoji = "📘",
                rewardEmoji = "🏅",
                illustrationStyle = "CLEAN"
            )
            age < 10 -> StudentAgePresentation(
                modeId = "CHILD",
                greeting = "أهلاً يا بطل المعرفة!",
                learningHint = "هيا نتعلم بالصور والأنشطة والمكافآت.",
                usesPlayfulLanguage = true,
                mascotEmoji = "🧸",
                heroEmoji = "🌈",
                rewardEmoji = "⭐",
                illustrationStyle = "PLAYFUL"
            )
            age < 13 -> StudentAgePresentation(
                modeId = "PRETEEN",
                greeting = "مرحباً يا مستكشف المعرفة!",
                learningHint = "اكتشف أفكاراً جديدة وتقدم مع كل إنجاز.",
                usesPlayfulLanguage = true,
                mascotEmoji = "🦊",
                heroEmoji = "🧩",
                rewardEmoji = "🏅",
                illustrationStyle = "CURIOUS"
            )
            age < 18 -> StudentAgePresentation(
                modeId = "TEEN",
                greeting = "أهلاً بك، لنحقق تقدمك الدراسي",
                learningHint = "خطط لمذاكرتك وتابع تقدمك نحو أهدافك.",
                usesPlayfulLanguage = false,
                mascotEmoji = "🚀",
                heroEmoji = "🎯",
                rewardEmoji = "🏆",
                illustrationStyle = "MODERN"
            )
            else -> StudentAgePresentation(
                modeId = "ADULT",
                greeting = "مرحباً بك في مساحة تعلمك",
                learningHint = "نظم مقرراتك ومراجعك وأهدافك الأكاديمية.",
                usesPlayfulLanguage = false,
                mascotEmoji = "🎓",
                heroEmoji = "📚",
                rewardEmoji = "◆",
                illustrationStyle = "PROFESSIONAL"
            )
        }
    }
}
