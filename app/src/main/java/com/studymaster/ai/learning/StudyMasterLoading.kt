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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB9DDF1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(
                    androidx.compose.ui.graphics.Color(0xFFF1F8FF),
                    androidx.compose.ui.graphics.Color.White
                ))).padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(104.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.radialGradient(listOf(
                        androidx.compose.ui.graphics.Color(0xFFE2F2FF),
                        androidx.compose.ui.graphics.Color.White
                    )))
                    .border(1.dp, androidx.compose.ui.graphics.Color(0xFFD5E8FA), RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) { AnimatedStudyMasterLoadingLogo(Modifier.size(76.dp)) }
            Text(message, color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            if (progress == null) {
                androidx.compose.material3.LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(0.72f),
                    color = androidx.compose.ui.graphics.Color(0xFF2B91CF),
                    trackColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA)
                )
            } else {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth(0.72f),
                    color = androidx.compose.ui.graphics.Color(0xFF2B91CF),
                    trackColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA)
                )
                Text(
                    "${((targetProgress ?: 0f) * 100f).roundToInt()}%",
                    color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            if (!detail.isNullOrBlank()) Text(detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
