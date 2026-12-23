package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class CoordinatePoint(val x: Int, val y: Int) {
    fun isValid(limit: Int = 10): Boolean = limit in 1..50 && x in -limit..limit && y in -limit..limit
}

@Composable
fun CoordinatePlaneLab(modifier: Modifier = Modifier) {
    var point by remember { mutableStateOf(CoordinatePoint(3, 2)) }
    Column(modifier = modifier) {
        Text("مختبر المستوى الإحداثي", style = MaterialTheme.typography.titleMedium)
        Text("اسحب النقطة لتغيير موقعها: (${point.x}, ${point.y})")
        Canvas(
            Modifier.fillMaxWidth().height(240.dp).pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val unit = minOf(size.width, size.height) / 24f
                    val originX = size.width / 2f
                    val originY = size.height / 2f
                    val x = ((change.position.x - originX) / unit).roundToInt().coerceIn(-10, 10)
                    val y = ((originY - change.position.y) / unit).roundToInt().coerceIn(-10, 10)
                    point = CoordinatePoint(x, y)
                    change.consume()
                }
            }
        ) {
            val unit = minOf(size.width, size.height) / 24f
            val ox = size.width / 2f
            val oy = size.height / 2f
            for (i in -10..10) {
                val offset = i * unit
                drawLine(Color(0xFF46566B), Offset(ox + offset, 0f), Offset(ox + offset, size.height), 1f)
                drawLine(Color(0xFF46566B), Offset(0f, oy + offset), Offset(size.width, oy + offset), 1f)
            }
            drawLine(Color(0xFFE5C56A), Offset(0f, oy), Offset(size.width, oy), 3f)
            drawLine(Color(0xFFE5C56A), Offset(ox, 0f), Offset(ox, size.height), 3f)
            drawCircle(Color(0xFFB88CFF), 10f, Offset(ox + point.x * unit, oy - point.y * unit))
        }
    }
}
