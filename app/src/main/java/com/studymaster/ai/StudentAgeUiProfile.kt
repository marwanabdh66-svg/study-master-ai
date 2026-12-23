package com.studymaster.ai

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Layout tokens that make every screen easier to use at different learning ages.
 * Values are intentionally conservative so older phones retain a compact layout.
 */
data class StudentAgeUiProfile(
    val modeId: String,
    val pagePaddingDp: Float,
    val sectionSpacingDp: Float,
    val bodyTextScale: Float,
    val headingTextScale: Float,
    val minimumControlHeightDp: Float,
    val navigationLabelSp: Float
)

fun normalizeStudentAgeInput(value: String): String {
    // Decimal and signed values must not collapse into a different valid age
    // (for example, "3.5" must never become "35").
    if (value.any { it in setOf('-', '+', '.', ',', '٫', '٬') }) return ""
    return buildString {
        value.forEach { character ->
            val normalized = when (character) {
                in '٠'..'٩' -> '0' + (character - '٠')
                in '۰'..'۹' -> '0' + (character - '۰')
                else -> character
            }
            if (normalized in '0'..'9') append(normalized)
        }
    }.take(3)
}

object StudentAgeUiProfileResolver {
    fun resolve(ageText: String): StudentAgeUiProfile {
        val age = normalizeStudentAgeInput(ageText).toIntOrNull()
        return when {
            age != null && age in 4..9 -> StudentAgeUiProfile(
                modeId = "CHILD",
                pagePaddingDp = 18f,
                sectionSpacingDp = 17f,
                bodyTextScale = 1.14f,
                headingTextScale = 1.12f,
                minimumControlHeightDp = 54f,
                navigationLabelSp = 11.5f
            )
            age != null && age in 10..12 -> StudentAgeUiProfile(
                modeId = "PRETEEN",
                pagePaddingDp = 18f,
                sectionSpacingDp = 15f,
                bodyTextScale = 1.08f,
                headingTextScale = 1.06f,
                minimumControlHeightDp = 51f,
                navigationLabelSp = 11f
            )
            age != null && age in 13..17 -> StudentAgeUiProfile(
                modeId = "TEEN",
                pagePaddingDp = 18f,
                sectionSpacingDp = 14f,
                bodyTextScale = 1.02f,
                headingTextScale = 1.02f,
                minimumControlHeightDp = 48f,
                navigationLabelSp = 10.5f
            )
            age != null && age in 18..100 -> StudentAgeUiProfile(
                modeId = "ADULT",
                pagePaddingDp = 18f,
                sectionSpacingDp = 14f,
                bodyTextScale = 1f,
                headingTextScale = 1f,
                minimumControlHeightDp = 48f,
                navigationLabelSp = 10.5f
            )
            else -> StudentAgeUiProfile(
                modeId = "GENERAL",
                pagePaddingDp = 18f,
                sectionSpacingDp = 14f,
                bodyTextScale = 1f,
                headingTextScale = 1f,
                minimumControlHeightDp = 48f,
                navigationLabelSp = 10.5f
            )
        }
    }
}

val LocalStudentAgeUiProfile = staticCompositionLocalOf {
    StudentAgeUiProfileResolver.resolve("")
}
