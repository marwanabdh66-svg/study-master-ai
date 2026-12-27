package com.studymaster.ai

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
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
            primary = Color(0xFF1769E0), onPrimary = Color.White,
            primaryContainer = Color(0xFFDCEBFF), onPrimaryContainer = Color(0xFF1D426F),
            secondary = Color(0xFFE2B84D), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF1C9), onSecondaryContainer = Color(0xFF624B13),
            tertiary = Color(0xFF36BDE8), background = Color(0xFFEAF6FF),
            surface = Color.White, ink = Color(0xFF29364A), muted = Color(0xFF59677B),
            border = Color(0xFFD1E7F2), surfaceVariant = Color(0xFFE2F3FC),
            outlineVariant = Color(0xFFBEDFEE), inversePrimary = Color(0xFFA9C9F3)
        )
        age != null && age in 10..12 -> AgePalette(
            primary = Color(0xFF1682C8), onPrimary = Color.White,
            primaryContainer = Color(0xFFDDE9F8), onPrimaryContainer = Color(0xFF1B416D),
            secondary = Color(0xFFD7A943), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF0C8), onSecondaryContainer = Color(0xFF624B13),
            tertiary = Color(0xFF36BDE8), background = Color(0xFFEAF6FF),
            surface = Color.White, ink = Color(0xFF26364A), muted = Color(0xFF586A80),
            border = Color(0xFFD1E7F2), surfaceVariant = Color(0xFFE2F3FC),
            outlineVariant = Color(0xFFBEDFEE), inversePrimary = Color(0xFFA8C5E8)
        )
        age != null && age in 13..17 -> AgePalette(
            primary = Color(0xFF315BB6), onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE8FF), onPrimaryContainer = Color(0xFF173B78),
            secondary = Color(0xFFD6AE4D), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF1CF), onSecondaryContainer = Color(0xFF624B13),
            tertiary = Color(0xFF36BDE8), background = Color(0xFFEAF6FF),
            surface = Color.White, ink = Color(0xFF26344D), muted = Color(0xFF58677F),
            border = Color(0xFFD1E7F2), surfaceVariant = Color(0xFFE2F3FC),
            outlineVariant = Color(0xFFBEDFEE), inversePrimary = Color(0xFFAAB8E2)
        )
        else -> AgePalette(
            primary = Color(0xFF173F91), onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE8FF), onPrimaryContainer = Color(0xFF173B78),
            secondary = Color(0xFFEBC65F), onSecondary = Color(0xFF352807),
            secondaryContainer = Color(0xFFFFF3D5), onSecondaryContainer = Color(0xFF6D4D12),
            tertiary = Color(0xFF36BDE8), background = Color(0xFFEAF6FF),
            surface = Color.White, ink = Color(0xFF26344D), muted = Color(0xFF58677F),
            border = Color(0xFFD1E7F2), surfaceVariant = Color(0xFFE2F3FC),
            outlineVariant = Color(0xFFBEDFEE), inversePrimary = Color(0xFFB5C1E8)
        )
    }
}

private fun colorSchemeFor(ageText: String, darkMode: Boolean = false) = paletteForAge(ageText).let { p ->
    if (darkMode) darkColorScheme(
        primary = Color(0xFF8AB9FF), onPrimary = Color(0xFF062B5E),
        primaryContainer = Color(0xFF174B86), onPrimaryContainer = Color(0xFFDCEBFF),
        secondary = Color(0xFFE7C66D), onSecondary = Color(0xFF382A05),
        secondaryContainer = Color(0xFF5B4717), onSecondaryContainer = Color(0xFFFFF1C9),
        tertiary = Color(0xFF75D6F2), onTertiary = Color(0xFF06384B),
        background = Color(0xFF101B2C), onBackground = Color(0xFFE8F1FF),
        surface = Color(0xFF17263B), onSurface = Color(0xFFE8F1FF),
        surfaceVariant = Color(0xFF263A55), onSurfaceVariant = Color(0xFFB8C9DF),
        outline = Color(0xFF536C8A), outlineVariant = Color(0xFF354B66),
        inverseSurface = Color(0xFFE8F1FF), inverseOnSurface = Color(0xFF17263B),
        inversePrimary = Color(0xFF315B96), scrim = Color(0x99000000),
        error = Color(0xFFFFB4AB), onError = Color(0xFF690005)
    ) else lightColorScheme(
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
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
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
fun StudyMasterTheme(studentAge: String = "", darkMode: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorSchemeFor(studentAge, darkMode),
        typography = typographyForAge(studentAge),
        shapes = StudyShapes
    ) {
        content()
    }
}
