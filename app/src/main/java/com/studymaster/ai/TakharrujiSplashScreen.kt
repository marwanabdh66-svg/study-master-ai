package com.studymaster.ai

import android.graphics.BitmapFactory
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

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

    val reveal by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1100, easing = FastOutSlowInEasing),
        label = "splash-wave-reveal"
    )
    val exit by animateFloatAsState(
        targetValue = if (isReady) 0f else 1f,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "splash-exit"
    )
    val loop = rememberInfiniteTransition(label = "splash-motion")
    val shimmer by loop.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash-shimmer"
    )
    val breath by loop.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash-breath"
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            bitmap = background,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Image(
            bitmap = logo,
            contentDescription = "شعار تخرجي",
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(300.dp)
                .drawWithContent {
                    val visibleHeight = size.height * reveal
                    val wave = size.height * (1f - reveal)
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
                        drawContent()
                        if (reveal >= 0.99f && !isReady) {
                            val centerX = size.width * shimmer
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        androidx.compose.ui.graphics.Color.Transparent,
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.32f),
                                        androidx.compose.ui.graphics.Color.Transparent
                                    ),
                                    start = Offset(centerX - size.width * 0.32f, 0f),
                                    end = Offset(centerX + size.width * 0.32f, size.height)
                                ),
                                blendMode = BlendMode.SrcAtop
                            )
                        }
                    }
                }
                .then(
                    Modifier.drawWithContent {
                        drawContext.transform.scale(exit * breath, exit * breath, center)
                        drawContext.transform.translate(0f, (1f - exit) * -size.height * 0.035f)
                        drawContent()
                        drawContext.transform.translate(0f, (1f - exit) * size.height * 0.035f)
                        drawContext.transform.scale(1f / (exit * breath).coerceAtLeast(0.001f),
                            1f / (exit * breath).coerceAtLeast(0.001f), center)
                    }
                ),
            contentScale = ContentScale.Fit
        )
    }
}
