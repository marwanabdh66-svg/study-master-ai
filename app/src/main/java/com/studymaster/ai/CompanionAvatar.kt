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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.studymaster.ai.learning.CompanionStage

enum class CompanionMood { FRIENDLY, HAPPY, THINKING, CELEBRATING, POINTING }

enum class CompanionGender(
    val labelAr: String,
    val companionNameAr: String,
    val companionDescriptionAr: String
) {
    FEMALE("أنثى", "ساحرة القمر", "ساحرة القمر الخيالية"),
    MALE("ذكر", "ساحر النجوم", "ساحر النجوم الخيالي")
}

data class CompanionVisual(
    val body: Color,
    val light: Color,
    val accent: Color,
    val shadow: Color,
    val eye: Color,
    val aura: Color
)

/** Original upright fantasy game companions: the Star Mage and the Moon Sorceress. */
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
    motionEnabled: Boolean = true,
    mood: CompanionMood = CompanionMood.FRIENDLY
) {
    val v = CompanionVisualResolver.resolve(stage, gender)
    val transition = rememberInfiniteTransition(label = "fantasy_companion")
    val bob by transition.animateFloat(0f, if (motionEnabled) -4f else 0f,
        infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float")
    val breathe by transition.animateFloat(1f, if (motionEnabled) 1.035f else 1f,
        infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe")
    val sway by transition.animateFloat(-2.5f, if (motionEnabled) 2.5f else 0f,
        infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway")
    val wave by transition.animateFloat(-1f, if (motionEnabled) 1f else 0f,
        infiniteRepeatable(tween(620, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "wave")
    val blink by transition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(3600), RepeatMode.Restart), label = "blink")

    Canvas(modifier.size(size).offset(y = bob.dp).graphicsLayer {
        scaleX = breathe
        scaleY = breathe
        rotationZ = sway
    }.semantics {
        val creature = gender.companionDescriptionAr
        contentDescription = "$creature، الرفيق ${gender.labelAr}، ${stage.titleAr}"
    }) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * .5f
        fun p(x: Float, y: Float) = Offset(w * x, h * y)
        val stroke = w * .025f

        // Ground glow and a small magical halo.
        drawOval(v.aura, p(.18f, .91f), Size(w * .64f, h * .07f))
        drawCircle(v.aura, w * .39f, p(.5f, .43f))
        drawCircle(v.accent, w * .025f, p(.16f, .20f))
        drawCircle(v.light, w * .022f, p(.84f, .27f))

        // A flowing cape behind the upright mage.
        val cape = Path().apply {
            moveTo(w * .34f, h * .36f)
            cubicTo(w * .12f, h * .47f, w * .18f, h * .78f, w * .25f, h * .88f)
            quadraticTo(w * .50f, h * .82f, w * .75f, h * .88f)
            cubicTo(w * .82f, h * .70f, w * .88f, h * .47f, w * .66f, h * .36f)
            close()
        }
        drawPath(cape, v.shadow)
        drawPath(cape, v.accent.copy(alpha = .8f), style = Stroke(stroke))

        // Two visible legs and boots: both companions stand upright on two feet.
        drawRoundRect(v.shadow, p(.365f, .68f), Size(w * .105f, h * .20f), androidx.compose.ui.geometry.CornerRadius(w * .04f))
        drawRoundRect(v.shadow, p(.53f, .68f), Size(w * .105f, h * .20f), androidx.compose.ui.geometry.CornerRadius(w * .04f))
        drawRoundRect(v.body, p(.38f, .69f), Size(w * .075f, h * .18f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(v.body, p(.545f, .69f), Size(w * .075f, h * .18f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(v.accent, p(.345f, .84f), Size(w * .14f, h * .075f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(v.accent, p(.515f, .84f), Size(w * .14f, h * .075f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(v.shadow, p(.36f, .855f), Size(w * .11f, h * .035f), androidx.compose.ui.geometry.CornerRadius(w * .02f))
        drawRoundRect(v.shadow, p(.53f, .855f), Size(w * .11f, h * .035f), androidx.compose.ui.geometry.CornerRadius(w * .02f))

        // Long fantasy coat with a clear waist and two separate arms.
        val robe = Path().apply {
            moveTo(w * .39f, h * .34f)
            lineTo(w * .61f, h * .34f)
            cubicTo(w * .68f, h * .48f, w * .70f, h * .67f, w * .76f, h * .79f)
            lineTo(w * .24f, h * .79f)
            cubicTo(w * .30f, h * .65f, w * .32f, h * .48f, w * .39f, h * .34f)
            close()
        }
        drawPath(robe, v.body)
        drawPath(robe, v.accent, style = Stroke(stroke))
        drawRoundRect(v.shadow, p(.30f, .57f), Size(w * .40f, h * .055f), androidx.compose.ui.geometry.CornerRadius(w * .025f))
        drawRoundRect(v.accent, p(.455f, .55f), Size(w * .09f, h * .09f), androidx.compose.ui.geometry.CornerRadius(w * .025f))

        // Animated arms: friendly wave, celebration, or a clear pointing gesture.
        val leftHand = when (mood) {
            CompanionMood.CELEBRATING -> p(.16f, .29f)
            CompanionMood.POINTING -> p(.13f, .47f)
            else -> p(.19f, .54f)
        }
        val rightHand = when (mood) {
            CompanionMood.CELEBRATING -> p(.84f, .29f)
            CompanionMood.POINTING -> p(.89f, .22f)
            else -> p(.81f, .52f)
        }
        drawLine(v.shadow, p(.38f, .39f), leftHand, w * .105f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(v.body, p(.38f, .39f), leftHand, w * .075f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        rotate(if (mood == CompanionMood.POINTING) -8f else 12f * wave, pivot = p(.62f, .39f)) {
            drawLine(v.shadow, p(.62f, .39f), rightHand, w * .105f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(v.body, p(.62f, .39f), rightHand, w * .075f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(v.light, w * .045f, rightHand)
            drawCircle(v.accent, w * .022f, rightHand)
        }
        drawCircle(v.light, w * .045f, leftHand)
        drawCircle(v.accent, w * .022f, leftHand)
        if (mood == CompanionMood.POINTING) {
            drawLine(v.accent, rightHand, p(.91f, .12f), w * .018f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }

        // Head, hair/hood silhouette, expressive eyes and a friendly smile.
        drawCircle(v.shadow, w * .185f, p(.50f, .235f))
        drawCircle(v.light, w * .158f, p(.50f, .235f))
        val hair = Path().apply {
            moveTo(w * .345f, h * .24f)
            cubicTo(w * .31f, h * .04f, w * .66f, h * .045f, w * .655f, h * .24f)
            lineTo(w * .60f, h * .18f)
            lineTo(w * .55f, h * .22f)
            lineTo(w * .50f, h * .16f)
            lineTo(w * .44f, h * .22f)
            close()
        }
        drawPath(hair, v.body)
        drawPath(hair, v.accent.copy(alpha = .9f), style = Stroke(stroke * .7f))
        val eyesClosed = blink in .94f.. .985f
        if (eyesClosed) {
            drawLine(v.eye, p(.425f, .245f), p(.465f, .245f), stroke * .8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(v.eye, p(.535f, .245f), p(.575f, .245f), stroke * .8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        } else {
            drawCircle(v.eye, w * .018f, p(.445f, .245f))
            drawCircle(v.eye, w * .018f, p(.555f, .245f))
            drawCircle(Color.White, w * .007f, p(.451f, .238f))
            drawCircle(Color.White, w * .007f, p(.561f, .238f))
        }
        if (mood == CompanionMood.HAPPY || mood == CompanionMood.CELEBRATING) {
            drawOval(v.shadow, topLeft = p(.465f, .285f), size = Size(w * .07f, h * .055f))
            drawOval(v.accent, topLeft = p(.48f, .292f), size = Size(w * .04f, h * .018f))
        } else if (mood == CompanionMood.THINKING) {
            drawCircle(v.shadow, w * .012f, p(.50f, .305f))
        } else {
            val smile = Path().apply {
                moveTo(w * .455f, h * .29f)
                quadraticTo(w * .50f, h * .325f, w * .545f, h * .29f)
            }
            drawPath(smile, v.shadow, style = Stroke(stroke * .7f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }

        // Gender-specific magical crest: star for the boy, crescent-like gem for the girl.
        if (gender == CompanionGender.MALE) {
            val crest = Path().apply {
                moveTo(cx, h * .055f); lineTo(w * .535f, h * .105f)
                lineTo(cx, h * .145f); lineTo(w * .465f, h * .105f); close()
            }
            drawPath(crest, v.accent)
        } else {
            drawCircle(v.accent, w * .055f, p(.50f, .105f))
            drawCircle(v.shadow, w * .045f, p(.52f, .095f))
        }

        // A luminous study crystal on the chest signals the learning companion.
        val crystal = Path().apply {
            moveTo(cx, h * .39f); lineTo(w * .555f, h * .435f)
            lineTo(cx, h * .48f); lineTo(w * .445f, h * .435f); close()
        }
        drawPath(crystal, v.accent)
        drawPath(crystal, v.light, style = Stroke(stroke * .6f))
        if (stage == CompanionStage.SCHOLAR || stage == CompanionStage.MASTER) {
            drawCircle(v.accent, w * .035f, p(.50f, .035f))
        }
    }
}
