package com.studymaster.ai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Offline vector artwork with a visual language selected for the student's age band. */
@Composable
fun AgeIllustration(style: String, emoji: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(colors.primaryContainer, Offset.Zero, Size(w, h), CornerRadius(w * 0.28f, h * 0.28f))
            when (style) {
                "PLAYFUL" -> {
                    drawCircle(colors.tertiary.copy(alpha = 0.30f), w * 0.19f, Offset(w * 0.18f, h * 0.20f))
                    drawCircle(colors.secondary.copy(alpha = 0.35f), w * 0.13f, Offset(w * 0.82f, h * 0.25f))
                    drawCircle(colors.primary.copy(alpha = 0.18f), w * 0.12f, Offset(w * 0.80f, h * 0.82f))
                    drawRoundRect(colors.tertiary.copy(alpha = 0.28f), Offset(w * 0.08f, h * 0.72f), Size(w * 0.22f, h * 0.12f), CornerRadius(w * 0.08f))
                }
                "CURIOUS" -> {
                    drawCircle(colors.tertiary.copy(alpha = 0.24f), w * 0.24f, Offset(w * 0.78f, h * 0.22f))
                    drawRoundRect(colors.primary.copy(alpha = 0.20f), Offset(w * 0.08f, h * 0.68f), Size(w * 0.34f, h * 0.18f), CornerRadius(w * 0.06f))
                    drawRoundRect(colors.secondary.copy(alpha = 0.25f), Offset(w * 0.62f, h * 0.65f), Size(w * 0.28f, h * 0.18f), CornerRadius(w * 0.05f))
                    drawLine(colors.tertiary, Offset(w * 0.18f, h * 0.20f), Offset(w * 0.42f, h * 0.10f), strokeWidth = w * 0.035f)
                }
                "MODERN" -> {
                    drawCircle(colors.tertiary.copy(alpha = 0.22f), w * 0.29f, Offset(w * 0.78f, h * 0.24f))
                    drawLine(colors.primary.copy(alpha = 0.55f), Offset(w * 0.12f, h * 0.78f), Offset(w * 0.84f, h * 0.18f), strokeWidth = w * 0.045f)
                    drawCircle(colors.secondary.copy(alpha = 0.40f), w * 0.07f, Offset(w * 0.16f, h * 0.22f))
                }
                "PROFESSIONAL" -> {
                    drawRoundRect(colors.primary.copy(alpha = 0.16f), Offset(w * 0.13f, h * 0.16f), Size(w * 0.74f, h * 0.68f), CornerRadius(w * 0.08f))
                    drawLine(colors.tertiary.copy(alpha = 0.70f), Offset(w * 0.25f, h * 0.28f), Offset(w * 0.75f, h * 0.28f), strokeWidth = w * 0.035f)
                    drawLine(colors.tertiary.copy(alpha = 0.55f), Offset(w * 0.25f, h * 0.72f), Offset(w * 0.75f, h * 0.72f), strokeWidth = w * 0.035f)
                }
                else -> {
                    drawCircle(colors.tertiary.copy(alpha = 0.22f), w * 0.22f, Offset(w * 0.78f, h * 0.22f))
                    drawRoundRect(colors.primary.copy(alpha = 0.14f), Offset(w * 0.12f, h * 0.70f), Size(w * 0.76f, h * 0.12f), CornerRadius(w * 0.05f))
                }
            }
        }
        Text(emoji, fontSize = if (style == "PLAYFUL") 34.sp else 30.sp, fontWeight = FontWeight.Bold)
    }
}
