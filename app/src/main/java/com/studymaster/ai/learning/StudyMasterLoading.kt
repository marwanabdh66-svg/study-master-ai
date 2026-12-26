package com.studymaster.ai.learning

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studymaster.ai.R
import kotlin.math.roundToInt

@Composable
fun AnimatedStudyMasterLoadingLogo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "study_master_loading_logo")
    val floatOffset by transition.animateFloat(-5f, 5f,
        animationSpec = infiniteRepeatable(tween(1_100), repeatMode = RepeatMode.Reverse), label = "logo_float")
    val pulse by transition.animateFloat(0.94f, 1.06f,
        animationSpec = infiniteRepeatable(tween(900), repeatMode = RepeatMode.Reverse), label = "logo_pulse")
    Image(
        painter = painterResource(id = R.drawable.study_master_logo),
        contentDescription = "شعار STUDY MASTER AI أثناء التحميل",
        modifier = modifier.graphicsLayer {
            translationY = floatOffset.dp.toPx()
            scaleX = pulse
            scaleY = pulse
        }
    )
}

@Composable
fun StudyMasterLoadingCard(message: String, detail: String? = null, progress: Float? = null, modifier: Modifier = Modifier) {
    val targetProgress = progress?.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress ?: 0f,
        animationSpec = tween(durationMillis = 420),
        label = "study_master_loading_progress"
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                .background(Brush.verticalGradient(listOf(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f)
                ))).padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(104.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.radialGradient(listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    )))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) { AnimatedStudyMasterLoadingLogo(Modifier.size(76.dp)) }
            Text(message, color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            if (progress == null) {
                androidx.compose.material3.LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(0.72f),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            } else {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth(0.72f),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "${((targetProgress ?: 0f) * 100f).roundToInt()}%",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            if (!detail.isNullOrBlank()) Text(detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
