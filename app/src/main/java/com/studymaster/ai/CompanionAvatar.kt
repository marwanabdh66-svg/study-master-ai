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
    motionEnabled: Boolean = true
) {
    val v = CompanionVisualResolver.resolve(stage, gender)
    val transition = rememberInfiniteTransition(label = "fantasy_companion")
    val bob by transition.animateFloat(0f, if (motionEnabled) -4f else 0f,
        infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float")
    val breathe by transition.animateFloat(1f, if (motionEnabled) 1.035f else 1f,
        infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe")

    Canvas(modifier.size(size).offset(y = bob.dp).graphicsLayer { scaleX = breathe; scaleY = breathe }.semantics {
        val creature = gender.companionDescriptionAr
        contentDescription = "$creature، الرفيق ${gender.labelAr}، ${stage.titleAr}"
    }) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * .5f
        fun p(x: Float, y: Float) = Offset(w * x, h * y)
        val outline = v.shadow.copy(alpha = .72f)
        val softGlow = androidx.compose.ui.graphics.Brush.radialGradient(
            colors = listOf(v.aura, v.aura.copy(alpha = .02f), Color.Transparent),
            center = p(.5f, .53f), radius = w * .55f
        )
        val bodyBrush = androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(v.light, v.body, v.shadow), start = p(.25f, .22f), end = p(.78f, .86f)
        )
        val trimBrush = androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(v.accent.copy(alpha = .72f), v.accent, v.light), start = p(.2f, .2f), end = p(.8f, .8f)
        )
        val stroke = w * .018f

        // Soft floating stage and subtle magical particles.
        drawCircle(softGlow, w * .48f, p(.5f, .53f))
        drawOval(v.shadow.copy(alpha = .18f), p(.20f, .90f), Size(w * .60f, h * .055f))
        drawCircle(v.accent.copy(alpha = .9f), w * .022f, p(.17f, .30f))
        drawCircle(v.light, w * .018f, p(.82f, .24f))
        drawCircle(v.accent.copy(alpha = .65f), w * .013f, p(.83f, .69f))

        // Explorer backpack.
        drawRoundRect(v.shadow, p(.20f, .43f), Size(w * .60f, h * .34f), androidx.compose.ui.geometry.CornerRadius(w * .12f))
        drawRoundRect(v.accent.copy(alpha = .85f), p(.25f, .47f), Size(w * .50f, h * .26f), androidx.compose.ui.geometry.CornerRadius(w * .10f))

        // Rounded boots and legs.
        drawRoundRect(outline, p(.34f, .73f), Size(w * .15f, h * .17f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
        drawRoundRect(outline, p(.51f, .73f), Size(w * .15f, h * .17f), androidx.compose.ui.geometry.CornerRadius(w * .07f))
        drawRoundRect(bodyBrush, p(.36f, .74f), Size(w * .11f, h * .15f), androidx.compose.ui.geometry.CornerRadius(w * .055f))
        drawRoundRect(bodyBrush, p(.53f, .74f), Size(w * .11f, h * .15f), androidx.compose.ui.geometry.CornerRadius(w * .055f))
        drawRoundRect(trimBrush, p(.31f, .86f), Size(w * .20f, h * .075f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(trimBrush, p(.49f, .86f), Size(w * .20f, h * .075f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(outline, p(.34f, .89f), Size(w * .14f, h * .025f), androidx.compose.ui.geometry.CornerRadius(w * .015f))
        drawRoundRect(outline, p(.52f, .89f), Size(w * .14f, h * .025f), androidx.compose.ui.geometry.CornerRadius(w * .015f))

        // Rounded tunic and illuminated center panel.
        val tunic = Path().apply {
            moveTo(w * .35f, h * .39f)
            quadraticTo(w * .50f, h * .31f, w * .65f, h * .39f)
            cubicTo(w * .72f, h * .51f, w * .72f, h * .69f, w * .76f, h * .80f)
            quadraticTo(w * .50f, h * .86f, w * .24f, h * .80f)
            cubicTo(w * .28f, h * .66f, w * .28f, h * .51f, w * .35f, h * .39f)
            close()
        }
        drawPath(tunic, bodyBrush)
        drawPath(tunic, outline, style = Stroke(stroke))
        drawRoundRect(trimBrush, p(.405f, .51f), Size(w * .19f, h * .20f), androidx.compose.ui.geometry.CornerRadius(w * .055f))
        drawRoundRect(v.light.copy(alpha = .72f), p(.435f, .54f), Size(w * .13f, h * .14f), androidx.compose.ui.geometry.CornerRadius(w * .04f))

        // Welcoming arms and rounded hands.
        drawLine(outline, p(.34f, .45f), p(.17f, .61f), w * .13f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(bodyBrush, p(.34f, .45f), p(.17f, .61f), w * .095f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(outline, p(.66f, .45f), p(.83f, .61f), w * .13f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(bodyBrush, p(.66f, .45f), p(.83f, .61f), w * .095f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawCircle(v.light, w * .055f, p(.16f, .62f))
        drawCircle(v.light, w * .055f, p(.84f, .62f))
        drawCircle(v.accent, w * .025f, p(.16f, .62f))
        drawCircle(v.accent, w * .025f, p(.84f, .62f))

        // Expressive face, soft cheeks, bright eyes and a friendly smile.
        drawCircle(outline, w * .235f, p(.50f, .265f))
        drawCircle(bodyBrush, w * .215f, p(.50f, .265f))
        val fringe = Path().apply {
            moveTo(w * .30f, h * .245f)
            cubicTo(w * .27f, h * .07f, w * .69f, h * .07f, w * .70f, h * .245f)
            cubicTo(w * .62f, h * .19f, w * .57f, h * .225f, w * .50f, h * .17f)
            cubicTo(w * .43f, h * .23f, w * .37f, h * .19f, w * .30f, h * .245f)
            close()
        }
        drawPath(fringe, trimBrush)
        drawPath(fringe, outline, style = Stroke(stroke * .65f))
        drawCircle(v.shadow.copy(alpha = .18f), w * .035f, p(.365f, .315f))
        drawCircle(v.shadow.copy(alpha = .18f), w * .035f, p(.635f, .315f))
        drawCircle(v.eye, w * .027f, p(.425f, .275f))
        drawCircle(v.eye, w * .027f, p(.575f, .275f))
        drawCircle(Color.White, w * .010f, p(.433f, .265f))
        drawCircle(Color.White, w * .010f, p(.583f, .265f))
        val smile = Path().apply {
            moveTo(w * .455f, h * .335f)
            quadraticTo(w * .50f, h * .375f, w * .545f, h * .335f)
        }
        drawPath(smile, outline, style = Stroke(stroke * .8f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

        // Star pin or moon jewel keeps the two companion identities distinct.
        if (gender == CompanionGender.MALE) {
            val star = Path().apply {
                moveTo(cx, h * .035f); lineTo(w * .535f, h * .105f)
                lineTo(w * .61f, h * .115f); lineTo(w * .55f, h * .165f)
                lineTo(cx, h * .145f); lineTo(w * .45f, h * .165f)
                lineTo(w * .39f, h * .115f); lineTo(w * .465f, h * .105f); close()
            }
            drawPath(star, v.accent)
        } else {
            drawCircle(v.accent, w * .065f, p(.50f, .105f))
            drawCircle(v.light, w * .052f, p(.525f, .085f))
            drawCircle(v.shadow.copy(alpha = .25f), w * .012f, p(.47f, .10f))
        }

        // Luminous learning emblem.
        drawCircle(v.accent.copy(alpha = .35f), w * .09f, p(.50f, .60f))
        val emblem = Path().apply {
            moveTo(cx, h * .535f); lineTo(w * .56f, h * .60f)
            lineTo(cx, h * .665f); lineTo(w * .44f, h * .60f); close()
        }
        drawPath(emblem, trimBrush)
        drawPath(emblem, Color.White.copy(alpha = .75f), style = Stroke(stroke * .7f))
        if (stage == CompanionStage.SCHOLAR || stage == CompanionStage.MASTER) {
            drawCircle(v.accent, w * .028f, p(.50f, .025f))
            drawCircle(Color.White.copy(alpha = .8f), w * .010f, p(.50f, .025f))
        }
    }
}
