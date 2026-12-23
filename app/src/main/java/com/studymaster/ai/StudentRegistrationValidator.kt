package com.studymaster.ai

/**
 * Pure validation for the first registration step.
 * The UI displays the returned Arabic message; null means the identity fields are valid.
 */
object StudentRegistrationValidator {
    private val supportedTracks = setOf("مدرسي", "جامعي", "معهد")

    fun validateIdentity(name: String, ageText: String, educationTrack: String): String? {
        val normalizedName = name.trim()
        if (normalizedName.isEmpty()) return "أدخل اسم الطالب."
        if (normalizedName.length !in 2..60) return "يجب أن يكون الاسم بين حرفين و60 حرفاً."
        if (normalizedName.any { it.isISOControl() }) return "أزل الرموز غير الصالحة من الاسم."

        val age = normalizeStudentAgeInput(ageText).toIntOrNull()
        if (age == null || age !in 3..100) return "أدخل عمراً صحيحاً بين 3 و100."

        if (educationTrack !in supportedTracks) return "اختر نوع التعليم."
        return null
    }
}
