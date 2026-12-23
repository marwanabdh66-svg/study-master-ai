package com.studymaster.ai

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.studymaster.ai.learning.CompanionStage
import kotlin.math.cos
import kotlin.math.sin

enum class CompanionGender(val labelAr: String) { FEMALE("أنثى"), MALE("ذكر") }

data class CompanionVisual(
    val body: Color,
    val light: Color,
    val accent: Color,
    val shadow: Color,
    val eye: Color,
    val aura: Color
)

/** Original game-like fantasy creatures: a sky-drake and a moon-fox. */
object CompanionVisualResolver {
    fun resolve(stage: CompanionStage, gender: CompanionGender = CompanionGender.FEMALE): CompanionVisual {
        val level = when (stage) {
            CompanionStage.EGG, CompanionStage.HATCHLING -> 0
            CompanionStage.EXPLORER -> 1
            CompanionStage.SCHOLAR -> 2
            CompanionStage.MASTER -> 3
        }
        val palettes = if (gender == CompanionGender.MALE) listOf(
            CompanionVisual(Color(0xFF36A7B8), Color(0xFF9CE8E7), Color(0xFFFFC857), Color(0xFF17627D), Color(0xFF12354C), Color(0x5536D6E5)),
            CompanionVisual(Color(0xFF318FC2), Color(0xFF9CD9F4), Color(0xFFFFC857), Color(0xFF185B91), Color(0xFF102E50), Color(0x5546BDF2)),
            CompanionVisual(Color(0xFF3479C6), Color(0xFF9CC7FF), Color(0xFFFFD166), Color(0xFF234D91), Color(0xFF10284C), Color(0x554D8DFF)),
            CompanionVisual(Color(0xFF6859C8), Color(0xFFC2B8FF), Color(0xFFFFD166), Color(0xFF40318F), Color(0xFF21194E), Color(0x666E58FF))
        ) else listOf(
            CompanionVisual(Color(0xFFB66BC8), Color(0xFFF0B9F2), Color(0xFFFFD166), Color(0xFF75418F), Color(0xFF42214E), Color(0x55D78BFF)),
            CompanionVisual(Color(0xFFBA69B8), Color(0xFFF3B9E9), Color(0xFFFFD166), Color(0xFF82468D), Color(0xFF45234F), Color(0x55E18DFF)),
            CompanionVisual(Color(0xFF9870D5), Color(0xFFD8BFFF), Color(0xFFFFD166), Color(0xFF63469D), Color(0xFF35225F), Color(0x666E8DFF)),
            CompanionVisual(Color(0xFF7660C9), Color(0xFFC9BFFF), Color(0xFFFFE08A), Color(0xFF4A378E), Color(0xFF282052), Color(0x667F6BFF))
        )
        return palettes[level]
    }
}

@Composable
fun CompanionAvatar(
    stage: CompanionStage,
    gender: CompanionGender = CompanionGender.FEMALE,
    modifier: Modifier = Modifier,
    size: Dp = 92.dp,
    motionEnabled: Boolean = true
) {
    val v = CompanionVisualResolver.resolve(stage, gender)
    val transition = rememberInfiniteTransition(label = "fantasy_companion")
    val bob by transition.animateFloat(0f, if (motionEnabled) -4f else 0f,
        infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float")
    val breathe by transition.animateFloat(1f, if (motionEnabled) 1.035f else 1f,
        infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe")

    Canvas(modifier.size(size).offset(y = bob.dp).graphicsLayer { scaleX = breathe; scaleY = breathe }.semantics {
        val creature = if (gender == CompanionGender.MALE) "تنين السماء الخيالي" else "ثعلبة القمر الخيالية"
        contentDescription = "$creature، الرفيق ${gender.labelAr}، ${stage.titleAr}"
    }) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * .5f
        val cy = h * .59f
        fun point(x: Float, y: Float) = Offset(w * x, h * y)

        drawCircle(v.aura, w * .46f, point(.5f, .53f))
        drawCircle(v.accent, w * .035f, point(.12f, .22f))
        drawCircle(v.light, w * .025f, point(.87f, .31f))

        // Curled fox tail or spade-tipped dragon tail.
        val tail = Path().apply {
            moveTo(cx + w * .18f, cy + h * .12f)
            if (gender == CompanionGender.FEMALE) {
                cubicTo(w * .94f, h * .80f, w * .95f, h * .31f, w * .75f, h * .36f)
                cubicTo(w * .62f, h * .40f, w * .68f, h * .59f, w * .84f, h * .55f)
            } else {
                cubicTo(w * .96f, h * .78f, w * .91f, h * .43f, w * .78f, h * .47f)
                lineTo(w * .91f, h * .34f)
                lineTo(w * .72f, h * .37f)
            }
        }
        drawPath(tail, v.body, style = Stroke(w * .11f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawPath(tail, v.light, style = Stroke(w * .032f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

        // Little fantasy wings.
        val wing = Path().apply {
            moveTo(cx, cy)
            cubicTo(w * .05f, h * .12f, w * .08f, h * .52f, w * .38f, h * .53f)
            cubicTo(w * .29f, h * .35f, w * .39f, h * .28f, cx, cy)
            close()
        }
        drawPath(wing, v.shadow)
        drawPath(wing, v.light.copy(alpha = .7f), style = Stroke(w * .018f))
        val otherWing = Path().apply {
            moveTo(w - cx, cy)
            cubicTo(w * .95f, h * .12f, w * .92f, h * .52f, w * .62f, h * .53f)
            cubicTo(w * .71f, h * .35f, w * .61f, h * .28f, w - cx, cy)
            close()
        }
        drawPath(otherWing, v.shadow)
        drawPath(otherWing, v.light.copy(alpha = .7f), style = Stroke(w * .018f))

        // Moon-fox ears versus sky-drake horns.
        val headFeatures = Path().apply {
            if (gender == CompanionGender.FEMALE) {
                moveTo(cx - w * .28f, cy - h * .16f)
                lineTo(cx - w * .34f, cy - h * .54f)
                quadraticTo(cx - w * .08f, cy - h * .43f, cx - w * .08f, cy - h * .16f)
                close()
                moveTo(cx + w * .08f, cy - h * .16f)
                quadraticTo(cx + w * .10f, cy - h * .43f, cx + w * .34f, cy - h * .54f)
                lineTo(cx + w * .28f, cy - h * .16f)
                close()
            } else {
                moveTo(cx - w * .27f, cy - h * .17f)
                quadraticTo(cx - w * .39f, cy - h * .43f, cx - w * .16f, cy - h * .38f)
                lineTo(cx - w * .08f, cy - h * .14f)
                close()
                moveTo(cx + w * .08f, cy - h * .14f)
                lineTo(cx + w * .16f, cy - h * .38f)
                quadraticTo(cx + w * .39f, cy - h * .43f, cx + w * .27f, cy - h * .17f)
                close()
            }
        }
        drawPath(headFeatures, v.body)
        drawPath(headFeatures, v.light.copy(alpha = .8f), style = Stroke(w * .02f))
        drawCircle(v.accent, w * .045f, point(.5f, .12f))

        // Rounded creature body, luminous face, eyes and smile.
        drawOval(v.shadow, point(.19f, .28f), Size(w * .62f, h * .62f))
        drawOval(v.body, point(.22f, .25f), Size(w * .56f, h * .60f))
        drawOval(v.light, point(.29f, .36f), Size(w * .42f, h * .34f))
        drawOval(Color(0xFF17243F), point(.31f, .38f), Size(w * .38f, h * .28f))
        drawCircle(v.eye, w * .045f, point(.42f, .49f))
        drawCircle(v.eye, w * .045f, point(.58f, .49f))
        drawCircle(Color.White, w * .014f, point(.435f, .475f))
        drawCircle(Color.White, w * .014f, point(.595f, .475f))
        val smile = Path().apply {
            moveTo(w * .43f, h * .57f)
            quadraticTo(w * .50f, h * .65f, w * .57f, h * .57f)
        }
        drawPath(smile, v.accent, style = Stroke(w * .025f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

        // Evolving magical crystal and master-star.
        val crystal = Path().apply {
            moveTo(cx, cy + h * .13f)
            lineTo(cx + w * .075f, cy + h * .22f)
            lineTo(cx, cy + h * .31f)
            lineTo(cx - w * .075f, cy + h * .22f)
            close()
        }
        drawPath(crystal, v.accent)
        drawPath(crystal, v.light, style = Stroke(w * .014f))
        if (stage == CompanionStage.SCHOLAR || stage == CompanionStage.MASTER) {
            val star = Path().apply {
                for (i in 0 until 10) {
                    val angle = Math.PI * i / 5.0 - Math.PI / 2.0
                    val radius = if (i % 2 == 0) w * .075f else w * .032f
                    val x = cx + cos(angle).toFloat() * radius
                    val y = h * .20f + sin(angle).toFloat() * radius
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(star, v.accent)
        }
    }
}
