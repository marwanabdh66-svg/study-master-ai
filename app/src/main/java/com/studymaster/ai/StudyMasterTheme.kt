package com.studymaster.ai

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class AgePalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val border: Color,
    val surfaceVariant: Color,
    val outlineVariant: Color,
    val inversePrimary: Color
)

internal fun paletteForAge(ageText: String): AgePalette {
    val age = normalizeStudentAgeInput(ageText).toIntOrNull()
    return when {
        age != null && age in 4..9 -> AgePalette(
            primary = Color(0xFF345F9C), onPrimary = Color.White,
            primaryContainer = Color(0xFFDCEBFF), onPrimaryContainer = Color(0xFF1D426F),
            secondary = Color(0xFFE2B84D), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF1C9), onSecondaryContainer = Color(0xFF624B13),
            tertiary = Color(0xFF8A70C8), background = Color(0xFFFFFAF2),
            surface = Color.White, ink = Color(0xFF29364A), muted = Color(0xFF59677B),
            border = Color(0xFFE8E3D9), surfaceVariant = Color(0xFFF1F4FA),
            outlineVariant = Color(0xFFDADFE8), inversePrimary = Color(0xFFA9C9F3)
        )
        age != null && age in 10..12 -> AgePalette(
            primary = Color(0xFF2C568D), onPrimary = Color.White,
            primaryContainer = Color(0xFFDDE9F8), onPrimaryContainer = Color(0xFF1B416D),
            secondary = Color(0xFFD7A943), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF0C8), onSecondaryContainer = Color(0xFF624B13),
            tertiary = Color(0xFF7659B5), background = Color(0xFFF5F9FC),
            surface = Color.White, ink = Color(0xFF26364A), muted = Color(0xFF586A80),
            border = Color(0xFFE0E8EF), surfaceVariant = Color(0xFFEAF1F7),
            outlineVariant = Color(0xFFD5E0E9), inversePrimary = Color(0xFFA8C5E8)
        )
        age != null && age in 13..17 -> AgePalette(
            primary = Color(0xFF26345C), onPrimary = Color.White,
            primaryContainer = Color(0xFFE4E9F6), onPrimaryContainer = Color(0xFF26345C),
            secondary = Color(0xFFD6AE4D), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF1CF), onSecondaryContainer = Color(0xFF624B13),
            tertiary = Color(0xFF6E5AA8), background = Color(0xFFF3F6FC),
            surface = Color.White, ink = Color(0xFF26344D), muted = Color(0xFF58677F),
            border = Color(0xFFE1E7F1), surfaceVariant = Color(0xFFEBF0F8),
            outlineVariant = Color(0xFFD8E0EB), inversePrimary = Color(0xFFAAB8E2)
        )
        else -> AgePalette(
            primary = Color(0xFF26345C), onPrimary = Color.White,
            primaryContainer = Color(0xFFE8ECF7), onPrimaryContainer = Color(0xFF26345C),
            secondary = Color(0xFFEBC65F), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF3D5), onSecondaryContainer = Color(0xFF6D4D12),
            tertiary = Color(0xFF7765C8), background = Color(0xFFF4F6FB),
            surface = Color.White, ink = Color(0xFF26344D), muted = Color(0xFF58677F),
            border = Color(0xFFE4E9F2), surfaceVariant = Color(0xFFEDF1F7),
            outlineVariant = Color(0xFFD8E0EB), inversePrimary = Color(0xFFB5C1E8)
        )
    }
}

private fun colorSchemeFor(ageText: String) = paletteForAge(ageText).let { p ->
    lightColorScheme(
        primary = p.primary, onPrimary = p.onPrimary,
        primaryContainer = p.primaryContainer, onPrimaryContainer = p.onPrimaryContainer,
        secondary = p.secondary, onSecondary = p.onSecondary,
        secondaryContainer = p.secondaryContainer, onSecondaryContainer = p.onSecondaryContainer,
        tertiary = p.tertiary, onTertiary = Color.White,
        background = p.background, onBackground = p.ink,
        surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.surfaceVariant, onSurfaceVariant = p.muted,
        outline = p.border, outlineVariant = p.outlineVariant,
        surfaceTint = p.primary, inverseSurface = Color(0xFF101B35),
        inverseOnSurface = Color(0xFFF4F6FB), inversePrimary = p.inversePrimary,
        scrim = Color(0x990B1428), error = Color(0xFFB3261E), onError = Color.White
    )
}

private val StudyTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, lineHeight = 42.sp),
    displayMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp),
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 31.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp)
)

private val StudyShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)


private fun scaledTextStyle(style: TextStyle, scale: Float): TextStyle = style.copy(
    fontSize = style.fontSize * scale,
    lineHeight = style.lineHeight * scale
)

private fun typographyForAge(ageText: String): Typography {
    val profile = StudentAgeUiProfileResolver.resolve(ageText)
    val body = profile.bodyTextScale
    val heading = profile.headingTextScale
    return StudyTypography.copy(
        displayLarge = scaledTextStyle(StudyTypography.displayLarge, heading),
        displayMedium = scaledTextStyle(StudyTypography.displayMedium, heading),
        displaySmall = scaledTextStyle(StudyTypography.displaySmall, heading),
        headlineLarge = scaledTextStyle(StudyTypography.headlineLarge, heading),
        headlineMedium = scaledTextStyle(StudyTypography.headlineMedium, heading),
        headlineSmall = scaledTextStyle(StudyTypography.headlineSmall, heading),
        titleLarge = scaledTextStyle(StudyTypography.titleLarge, heading),
        titleMedium = scaledTextStyle(StudyTypography.titleMedium, body),
        titleSmall = scaledTextStyle(StudyTypography.titleSmall, body),
        bodyLarge = scaledTextStyle(StudyTypography.bodyLarge, body),
        bodyMedium = scaledTextStyle(StudyTypography.bodyMedium, body),
        bodySmall = scaledTextStyle(StudyTypography.bodySmall, body),
        labelLarge = scaledTextStyle(StudyTypography.labelLarge, body),
        labelMedium = scaledTextStyle(StudyTypography.labelMedium, body),
        labelSmall = scaledTextStyle(StudyTypography.labelSmall, body)
    )
}

@Composable
fun StudyMasterTheme(studentAge: String = "", content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorSchemeFor(studentAge),
        typography = typographyForAge(studentAge),
        shapes = StudyShapes
    ) {
        content()
    }
}
