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

private val StudyNavy = Color(0xFF101B35)
private val StudyTeal = Color(0xFF087F79)
private val StudyGold = Color(0xFF805A16)
private val StudyCanvas = Color(0xFFF4F6FB)
private val StudySurface = Color(0xFFFFFFFF)
private val StudyInk = Color(0xFF26344D)
private val StudyMuted = Color(0xFF58677F)
private val StudyBorder = Color(0xFFE4E9F2)
private val StudyPurple = Color(0xFF7765C8)

private val StudyColorScheme = lightColorScheme(
    primary = StudyTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF5F2),
    onPrimaryContainer = Color(0xFF075B58),
    secondary = StudyGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF2D7),
    onSecondaryContainer = Color(0xFF6D4D12),
    tertiary = StudyPurple,
    onTertiary = Color.White,
    background = StudyCanvas,
    onBackground = StudyInk,
    surface = StudySurface,
    onSurface = StudyInk,
    surfaceVariant = Color(0xFFEDF1F7),
    onSurfaceVariant = StudyMuted,
    outline = StudyBorder,
    outlineVariant = Color(0xFFD8E0EB),
    surfaceTint = StudyTeal,
    inverseSurface = StudyNavy,
    inverseOnSurface = Color(0xFFF4F6FB),
    inversePrimary = Color(0xFF8DE0D9),
    scrim = Color(0x990B1428),
    error = Color(0xFFB3261E),
    onError = Color.White
)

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

@Composable
fun StudyMasterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyColorScheme,
        typography = StudyTypography,
        shapes = StudyShapes,
        content = content
    )
}
