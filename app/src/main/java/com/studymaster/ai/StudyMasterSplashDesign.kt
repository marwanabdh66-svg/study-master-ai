package com.studymaster.ai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudyMasterSplashDesign() {
    val royalBlue = Color(0xFF0757C9)
    val deepBlue = Color(0xFF063B96)
    val cyan = Color(0xFF36B9E8)
    val gold = Color(0xFFF4C542)
    val navy = Color(0xFF082D59)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1689E8),
                        0.42f to Color(0xFF0864D5),
                        1.0f to deepBlue
                    )
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp)
                .align(Alignment.BottomCenter)
        ) {
            val cyanWave = Path().apply {
                moveTo(0f, size.height * 0.22f)
                cubicTo(size.width * 0.20f, size.height * 0.02f, size.width * 0.34f, size.height * 0.50f, size.width * 0.57f, size.height * 0.40f)
                cubicTo(size.width * 0.78f, size.height * 0.30f, size.width * 0.88f, size.height * 0.12f, size.width, size.height * 0.28f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(cyanWave, cyan)

            val goldWave = Path().apply {
                moveTo(0f, size.height * 0.18f)
                cubicTo(size.width * 0.09f, size.height * 0.03f, size.width * 0.18f, size.height * 0.12f, size.width * 0.27f, size.height * 0.34f)
                lineTo(size.width * 0.27f, size.height * 0.48f)
                cubicTo(size.width * 0.16f, size.height * 0.36f, size.width * 0.08f, size.height * 0.34f, 0f, size.height * 0.43f)
                close()
            }
            drawPath(goldWave, gold)

            val whiteBase = Path().apply {
                moveTo(0f, size.height * 0.48f)
                cubicTo(size.width * 0.22f, size.height * 0.34f, size.width * 0.40f, size.height * 0.72f, size.width * 0.62f, size.height * 0.62f)
                cubicTo(size.width * 0.80f, size.height * 0.54f, size.width * 0.90f, size.height * 0.43f, size.width, size.height * 0.55f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(whiteBase, Color.White)
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-18).dp)
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(154.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(4.dp, royalBlue, CircleShape)
                    .padding(7.dp)
                    .border(2.dp, Color(0xFF8CCDF4), CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Graduation cap: dark-blue mortarboard with a gold tassel hanging on the right.
                    val cap = Path().apply {
                        moveTo(w * 0.13f, h * 0.34f)
                        lineTo(w * 0.50f, h * 0.16f)
                        lineTo(w * 0.87f, h * 0.34f)
                        lineTo(w * 0.50f, h * 0.52f)
                        close()
                    }
                    drawPath(cap, navy)
                    val capBase = Path().apply {
                        moveTo(w * 0.27f, h * 0.40f)
                        lineTo(w * 0.29f, h * 0.55f)
                        quadraticTo(w * 0.50f, h * 0.69f, w * 0.71f, h * 0.55f)
                        lineTo(w * 0.73f, h * 0.40f)
                        quadraticTo(w * 0.50f, h * 0.57f, w * 0.27f, h * 0.40f)
                        close()
                    }
                    drawPath(capBase, Color(0xFF123F76))
                    drawLine(
                        gold,
                        Offset(w * 0.84f, h * 0.34f),
                        Offset(w * 0.84f, h * 0.59f),
                        strokeWidth = w * 0.025f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(gold, radius = w * 0.035f, center = Offset(w * 0.84f, h * 0.62f))

                    // Open book beneath the cap.
                    val leftPage = Path().apply {
                        moveTo(w * 0.13f, h * 0.63f)
                        quadraticTo(w * 0.31f, h * 0.56f, w * 0.49f, h * 0.69f)
                        lineTo(w * 0.49f, h * 0.88f)
                        quadraticTo(w * 0.30f, h * 0.77f, w * 0.13f, h * 0.82f)
                        close()
                    }
                    val rightPage = Path().apply {
                        moveTo(w * 0.51f, h * 0.69f)
                        quadraticTo(w * 0.69f, h * 0.56f, w * 0.87f, h * 0.63f)
                        lineTo(w * 0.87f, h * 0.82f)
                        quadraticTo(w * 0.70f, h * 0.77f, w * 0.51f, h * 0.88f)
                        close()
                    }
                    drawPath(leftPage, Color.White)
                    drawPath(rightPage, Color(0xFFEAF5FF))
                    drawPath(leftPage, navy, style = Stroke(width = w * 0.035f, cap = StrokeCap.Round))
                    drawPath(rightPage, navy, style = Stroke(width = w * 0.035f, cap = StrokeCap.Round))
                    drawLine(navy, Offset(w * 0.50f, h * 0.69f), Offset(w * 0.50f, h * 0.88f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF7AA9D8), Offset(w * 0.22f, h * 0.70f), Offset(w * 0.39f, h * 0.73f), strokeWidth = w * 0.012f)
                    drawLine(Color(0xFF7AA9D8), Offset(w * 0.61f, h * 0.73f), Offset(w * 0.78f, h * 0.70f), strokeWidth = w * 0.012f)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "STUDY",
                    color = Color.White,
                    fontSize = 39.sp,
                    lineHeight = 43.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MASTER",
                        color = Color.White,
                        fontSize = 37.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "AI",
                        color = gold,
                        fontSize = 37.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Text(
                text = "تعلم بذكاء .. حقق المزيد",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == 1) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (index == 1) royalBlue else Color(0xFF6EA8E8))
                )
            }
        }
    }
}
