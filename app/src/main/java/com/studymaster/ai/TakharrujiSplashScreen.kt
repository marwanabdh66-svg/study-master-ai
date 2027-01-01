package com.studymaster.ai

import android.graphics.BitmapFactory
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
internal fun TakharrujiSplashScreen(isReady: Boolean) {
    val context = LocalContext.current
    val background = remember {
        context.assets.open("takharruji_background.jpg").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }
    val logo = remember {
        context.assets.open("takharruji_logo.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }

    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
    }
    val revealProgress = reveal.value
    val exit by animateFloatAsState(
        targetValue = if (isReady) 0f else 1f,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "splash-exit"
    )
    val loop = rememberInfiniteTransition(label = "splash-motion")
    val breath by loop.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash-breath"
    )

    val sparklePhase by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash-sparkles"
    )
    val successStretch by animateFloatAsState(
        targetValue = if (isReady) 1.055f else 1f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "splash-success-stretch"
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            bitmap = background,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Canvas(Modifier.fillMaxSize()) {
            val sparkleColors = listOf(Color(0xFFF2A024), Color(0xFF1E70E7), Color(0xFFF2A024), Color(0xFF1E70E7), Color(0xFFF2A024), Color(0xFF1E70E7))
            val anchors = listOf(
                Offset(size.width * .28f, size.height * .34f),
                Offset(size.width * .72f, size.height * .31f),
                Offset(size.width * .19f, size.height * .48f),
                Offset(size.width * .81f, size.height * .51f),
                Offset(size.width * .34f, size.height * .67f),
                Offset(size.width * .68f, size.height * .66f)
            )
            anchors.forEachIndexed { index, anchor ->
                val phase = (sparklePhase + index * .17f) % 1f
                val visibility = kotlin.math.sin(phase * Math.PI).toFloat().coerceIn(0f, 1f)
                val drift = (phase - .5f) * 20f
                val radius = 2.2f + visibility * 2.2f
                val center = Offset(anchor.x + drift, anchor.y - visibility * 13f)
                drawCircle(sparkleColors[index].copy(alpha = visibility * .8f), radius, center)
                drawLine(sparkleColors[index].copy(alpha = visibility * .55f), Offset(center.x - radius * 1.8f, center.y), Offset(center.x + radius * 1.8f, center.y), strokeWidth = 1.2f)
                drawLine(sparkleColors[index].copy(alpha = visibility * .55f), Offset(center.x, center.y - radius * 1.8f), Offset(center.x, center.y + radius * 1.8f), strokeWidth = 1.2f)
            }
        }
        Image(
            bitmap = logo,
            contentDescription = "شعار تخرجي",
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(300.dp)
                .graphicsLayer {
                    alpha = exit
                    scaleX = exit * breath * successStretch
                    scaleY = exit * breath / successStretch
                    translationY = -(1f - exit) * size.height * 0.035f
                }
                .drawWithContent {
                    val wave = size.height * (1f - revealProgress)
                    val path = Path().apply {
                        moveTo(0f, wave)
                        cubicTo(
                            size.width * 0.25f, wave - size.height * 0.035f,
                            size.width * 0.72f, wave + size.height * 0.035f,
                            size.width, wave
                        )
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    clipPath(path) {
                        this@drawWithContent.drawContent()
                    }
                },
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
internal fun TakharrujiLoadingIndicator(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val logo = remember {
        context.assets.open("takharruji_logo.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }
    val motion = rememberInfiniteTransition(label = "takharruji-loading-indicator")
    val breath by motion.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loading-breath"
    )
    Image(
        bitmap = logo,
        contentDescription = "جارٍ التحميل",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(148.dp).graphicsLayer {
            scaleX = breath
            scaleY = breath
        }
    )
}
