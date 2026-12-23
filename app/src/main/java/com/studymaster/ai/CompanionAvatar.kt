package com.studymaster.ai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.studymaster.ai.learning.CompanionStage

data class CompanionVisual(
    val body: Color,
    val wing: Color,
    val accessory: CompanionAccessory
)

enum class CompanionAccessory { NONE, SPARK, LEARNER_CAP, MASTER_CROWN }
enum class CompanionGender(val labelAr: String) { FEMALE("أنثى"), MALE("ذكر") }

object CompanionVisualResolver {
    fun resolve(stage: CompanionStage, gender: CompanionGender = CompanionGender.FEMALE): CompanionVisual = when (stage) {
        CompanionStage.EGG -> CompanionVisual(Color(0xFFFFD76A), Color(0xFFFFE9A8), CompanionAccessory.NONE)
        CompanionStage.HATCHLING -> CompanionVisual(Color(0xFFFFC85A), Color(0xFFFFE29A), CompanionAccessory.SPARK)
        CompanionStage.EXPLORER -> CompanionVisual(Color(0xFFFFB84D), Color(0xFFFFD28A), CompanionAccessory.SPARK)
        CompanionStage.SCHOLAR -> CompanionVisual(Color(0xFF8CC9D8), Color(0xFFB9E0E8), CompanionAccessory.LEARNER_CAP)
        CompanionStage.MASTER -> CompanionVisual(Color(0xFFB79BE8), Color(0xFFD4C4F3), CompanionAccessory.MASTER_CROWN)
    }
}

/** Original lightweight vector companion, drawn locally without remote assets. */
@Composable
fun CompanionAvatar(
    stage: CompanionStage,
    gender: CompanionGender = CompanionGender.FEMALE,
    modifier: Modifier = Modifier,
    size: Dp = 92.dp,
    motionEnabled: Boolean = true
) {
    val visual = CompanionVisualResolver.resolve(stage, gender)
    val transition = rememberInfiniteTransition(label = "companion_idle")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (motionEnabled) -3.5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "companion_bob"
    )
    val breathing by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (motionEnabled) 1.025f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "companion_breathe"
    )
    Canvas(modifier = modifier.size(size).offset(y = bob.dp).graphicsLayer {
        scaleX = breathing
        scaleY = breathing
    }.semantics {
        contentDescription = "الرفيق التعليمي ${gender.labelAr}، ${stage.titleAr}"
    }) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.54f
        drawCircle(Color(0x1F6D7F91), radius = w * 0.43f, center = androidx.compose.ui.geometry.Offset(cx, cy + h * 0.035f))
        val body = Path().apply {
            moveTo(cx, cy - h * 0.36f)
            cubicTo(w * 0.16f, cy - h * 0.34f, w * 0.12f, cy + h * 0.30f, cx, cy + h * 0.34f)
            cubicTo(w * 0.88f, cy + h * 0.30f, w * 0.84f, cy - h * 0.34f, cx, cy - h * 0.36f)
            close()
        }
        drawPath(body, visual.body)
        if (gender == CompanionGender.FEMALE) {
            val ribbon = Path().apply {
                moveTo(cx + w * 0.18f, cy - h * 0.34f)
                lineTo(cx + w * 0.30f, cy - h * 0.45f)
                lineTo(cx + w * 0.29f, cy - h * 0.30f)
                lineTo(cx + w * 0.42f, cy - h * 0.33f)
                lineTo(cx + w * 0.30f, cy - h * 0.22f)
                close()
            }
            drawPath(ribbon, Color(0xFFFF80AB))
            drawCircle(Color(0xFFFFD1E0), w * 0.035f, androidx.compose.ui.geometry.Offset(cx + w * 0.29f, cy - h * 0.33f))
        } else {
            val tuft = Path().apply {
                moveTo(cx - w * 0.20f, cy - h * 0.30f)
                cubicTo(cx - w * 0.23f, cy - h * 0.50f, cx - w * 0.02f, cy - h * 0.48f, cx + w * 0.02f, cy - h * 0.36f)
                cubicTo(cx + w * 0.13f, cy - h * 0.47f, cx + w * 0.24f, cy - h * 0.40f, cx + w * 0.20f, cy - h * 0.28f)
                close()
            }
            drawPath(tuft, Color(0xFF315B78))
        }
        drawOval(visual.wing, androidx.compose.ui.geometry.Offset(w * 0.13f, cy - h * 0.03f), androidx.compose.ui.geometry.Size(w * 0.30f, h * 0.24f))
        drawOval(visual.wing, androidx.compose.ui.geometry.Offset(w * 0.57f, cy - h * 0.03f), androidx.compose.ui.geometry.Size(w * 0.30f, h * 0.24f))
        drawCircle(Color.White, w * 0.115f, androidx.compose.ui.geometry.Offset(cx - w * 0.13f, cy - h * 0.09f))
        drawCircle(Color.White, w * 0.115f, androidx.compose.ui.geometry.Offset(cx + w * 0.13f, cy - h * 0.09f))
        drawCircle(Color(0xFF243447), w * 0.052f, androidx.compose.ui.geometry.Offset(cx - w * 0.105f, cy - h * 0.08f))
        drawCircle(Color(0xFF243447), w * 0.052f, androidx.compose.ui.geometry.Offset(cx + w * 0.105f, cy - h * 0.08f))
        val beak = Path().apply {
            moveTo(cx, cy + h * 0.015f)
            lineTo(cx - w * 0.075f, cy + h * 0.12f)
            lineTo(cx + w * 0.075f, cy + h * 0.12f)
            close()
        }
        drawPath(beak, Color(0xFFFFA33B))
        drawLine(Color(0xFF8A5B38), androidx.compose.ui.geometry.Offset(cx - w * 0.12f, cy + h * 0.29f), androidx.compose.ui.geometry.Offset(cx - w * 0.19f, cy + h * 0.35f), strokeWidth = w * 0.025f)
        drawLine(Color(0xFF8A5B38), androidx.compose.ui.geometry.Offset(cx + w * 0.12f, cy + h * 0.29f), androidx.compose.ui.geometry.Offset(cx + w * 0.19f, cy + h * 0.35f), strokeWidth = w * 0.025f)
        when (visual.accessory) {
            CompanionAccessory.NONE -> Unit
            CompanionAccessory.SPARK -> {
                drawCircle(Color(0xFFFFD166), w * 0.055f, androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.16f))
                drawCircle(Color(0xFFFFD166), w * 0.035f, androidx.compose.ui.geometry.Offset(w * 0.19f, h * 0.23f))
            }
            CompanionAccessory.LEARNER_CAP -> {
                val cap = Path().apply { moveTo(cx - w * 0.25f, cy - h * 0.29f); lineTo(cx, cy - h * 0.43f); lineTo(cx + w * 0.25f, cy - h * 0.29f); close() }
                drawPath(cap, Color(0xFF315B78))
                drawLine(Color(0xFFFFD166), androidx.compose.ui.geometry.Offset(cx, cy - h * 0.43f), androidx.compose.ui.geometry.Offset(cx + w * 0.22f, cy - h * 0.34f), strokeWidth = w * 0.025f)
            }
            CompanionAccessory.MASTER_CROWN -> {
                val crown = Path().apply {
                    moveTo(cx - w * 0.24f, cy - h * 0.28f)
                    lineTo(cx - w * 0.20f, cy - h * 0.43f)
                    lineTo(cx - w * 0.04f, cy - h * 0.32f)
                    lineTo(cx, cy - h * 0.47f)
                    lineTo(cx + w * 0.08f, cy - h * 0.32f)
                    lineTo(cx + w * 0.22f, cy - h * 0.42f)
                    lineTo(cx + w * 0.24f, cy - h * 0.28f)
                    close()
                }
                drawPath(crown, Color(0xFFFFD166))
                drawPath(crown, Color(0xFFB9852E), style = Stroke(width = w * 0.018f))
            }
        }
    }
}
