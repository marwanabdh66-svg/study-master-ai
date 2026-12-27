package com.studymaster.ai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudyMasterSplashDesign() {
    val royalBlue = Color(0xFF0757C9)
    val deepBlue = Color(0xFF063B96)
    val cyan = Color(0xFF36B9E8)
    val gold = Color(0xFFF4C542)

    Box(
        modifier = Modifier.fillMaxSize().background(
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
            modifier = Modifier.fillMaxWidth().height(158.dp).align(Alignment.BottomCenter)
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
            modifier = Modifier.align(Alignment.Center).offset(y = (-18).dp).padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(154.dp).clip(CircleShape).background(Color.White)
                    .border(4.dp, royalBlue, CircleShape).padding(7.dp)
                    .border(2.dp, Color(0xFF8CCDF4), CircleShape).padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.study_master_logo),
                    contentDescription = "شعار STUDY MASTER AI",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Fit
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("STUDY", color = Color.White, fontSize = 39.sp, lineHeight = 43.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("MASTER", color = Color.White, fontSize = 37.sp, lineHeight = 42.sp,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                    Spacer(Modifier.width(7.dp))
                    Text("AI", color = gold, fontSize = 37.sp, lineHeight = 42.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
            Text("تعلم بذكاء .. حقق المزيد", color = Color.White, fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold)
        }

        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier.size(if (index == 1) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (index == 1) royalBlue else Color(0xFF6EA8E8))
                )
            }
        }
    }
}
