package com.studymaster.ai.learning

data class StudentAgePresentation(
    val modeId: String,
    val greeting: String,
    val learningHint: String,
    val usesPlayfulLanguage: Boolean
)

object StudentAgePresentationResolver {
    fun resolve(ageText: String): StudentAgePresentation {
        val age = ageText.toIntOrNull()
        return when {
            age == null || age !in 4..100 -> StudentAgePresentation(
                modeId = "GENERAL",
                greeting = "أهلاً بك في رحلتك التعليمية",
                learningHint = "تعلم خطوة بخطوة وبالطريقة التي تناسبك.",
                usesPlayfulLanguage = false
            )
            age < 12 -> StudentAgePresentation(
                modeId = "CHILD",
                greeting = "أهلاً يا بطل المعرفة!",
                learningHint = "هيا نتعلم بالصور والأنشطة والمكافآت.",
                usesPlayfulLanguage = true
            )
            age < 18 -> StudentAgePresentation(
                modeId = "TEEN",
                greeting = "أهلاً بك، لنحقق تقدمك الدراسي",
                learningHint = "خطط لمذاكرتك وتابع تقدمك نحو أهدافك.",
                usesPlayfulLanguage = false
            )
            else -> StudentAgePresentation(
                modeId = "ADULT",
                greeting = "مرحباً بك في مساحة تعلمك",
                learningHint = "نظم مقرراتك ومراجعك وأهدافك الأكاديمية.",
                usesPlayfulLanguage = false
            )
        }
    }
}
