package com.studymaster.ai

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.studymaster.ai.data.local.StudentStudyProfile
import com.studymaster.ai.learning.CompanionProgression
import kotlin.math.roundToInt

/** Persistent draggable companion shown above every main destination. */
@Composable
fun CompanionRoamingOverlay(
    profile: StudentStudyProfile,
    selectedDestination: Int,
    modifier: Modifier = Modifier
) {
    val stage = remember(profile.companionExperience) {
        CompanionProgression.fromExperience(profile.companionExperience).stage
    }
    val gender = if (profile.companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE
    val density = LocalDensity.current
    val avatarSize = 76.dp
    val avatarPx = with(density) { avatarSize.toPx() }
    val bubbleWidth = 190.dp
    val bubbleWidthPx = with(density) { bubbleWidth.toPx() }
    val bubbleHeightPx = with(density) { 58.dp.toPx() }
    var position by remember { mutableStateOf(Offset.Zero) }
    var expanded by remember { mutableStateOf(false) }
    val bobTransition = rememberInfiniteTransition(label = "companion_roaming_idle")
    val bob by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "companion_idle_bob"
    )

    BoxWithConstraints(modifier = modifier) {
        val maxX = with(density) { (maxWidth - avatarSize).toPx() }.coerceAtLeast(0f)
        val maxY = with(density) { (maxHeight - avatarSize).toPx() }.coerceAtLeast(0f)
        LaunchedEffect(maxX, maxY) {
            position = Offset(
                x = if (position == Offset.Zero) maxX else position.x.coerceIn(0f, maxX),
                y = if (position == Offset.Zero) maxY * 0.72f else position.y.coerceIn(0f, maxY)
            )
        }

        if (expanded) {
            val bubbleX = (position.x - bubbleWidthPx + avatarPx).coerceIn(
                0f, (constraints.maxWidth - bubbleWidthPx).coerceAtLeast(0f)
            )
            val bubbleY = (position.y - bubbleHeightPx - with(density) { 12.dp.toPx() }).coerceAtLeast(0f)
            Surface(
                modifier = Modifier.offset { IntOffset(bubbleX.roundToInt(), bubbleY.roundToInt()) }.width(bubbleWidth),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 5.dp
            ) {
                val message = when (selectedDestination) {
                    1 -> "أنا هنا لمساعدتك في فهم الدرس خطوة بخطوة."
                    2 -> "اختر كتاباً أو مادة، وسأرافقك في التعلم."
                    3 -> "اقرأ السؤال بهدوء ثم أجب بثقة."
                    4 -> "يمكنك تعديل مسارك وإعداداتك من هذه الصفحة."
                    else -> "مرحباً ${profile.studentName}، هيا ننجز هدفاً جديداً!"
                }
                Text(
                    text = message,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        position.x.roundToInt(),
                        (position.y + with(density) { bob.dp.toPx() }).roundToInt()
                    )
                }
                .size(avatarSize)
                .pointerInput(maxX, maxY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        position = Offset(
                            x = (position.x + dragAmount.x).coerceIn(0f, maxX),
                            y = (position.y + dragAmount.y).coerceIn(0f, maxY)
                        )
                    }
                }
                .clickable { expanded = !expanded }
                .semantics {
                    contentDescription = "الرفيق الذكي المتحرك. اسحب لتحريكه واضغط لعرض المساعدة."
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.size(avatarSize),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 5.dp,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CompanionAvatar(stage = stage, gender = gender, size = 66.dp)
                }
            }
        }
    }
}
