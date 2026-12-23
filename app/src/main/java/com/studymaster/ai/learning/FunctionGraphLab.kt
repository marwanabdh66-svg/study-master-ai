package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.sin

enum class GraphFunctionKind(val label: String) {
    LINEAR("خطية"), QUADRATIC("تربيعية"), SINE("جيبية"), RECIPROCAL("مقلوب")
}

data class FunctionGraphState(
    val kind: GraphFunctionKind = GraphFunctionKind.LINEAR,
    val coefficient: Double = 1.0,
    val offset: Double = 0.0
) {
    fun isValid(): Boolean = coefficient.isFinite() && coefficient in -5.0..5.0 &&
        offset.isFinite() && offset in -10.0..10.0

    fun evaluate(x: Double): Double? {
        if (!isValid() || !x.isFinite() || x !in -10.0..10.0) return null
        val y = when (kind) {
            GraphFunctionKind.LINEAR -> coefficient * x + offset
            GraphFunctionKind.QUADRATIC -> coefficient * x * x + offset
            GraphFunctionKind.SINE -> coefficient * sin(x) + offset
            GraphFunctionKind.RECIPROCAL -> if (x == 0.0) return null else coefficient / x + offset
        }
        return y.takeIf { it.isFinite() && it in -50.0..50.0 }
    }

    fun samplePoints(sampleCount: Int = 121): List<Pair<Double, Double>> {
        require(sampleCount in 3..2_001)
        return (0 until sampleCount).mapNotNull { index ->
            val x = -10.0 + 20.0 * index / (sampleCount - 1)
            evaluate(x)?.let { x to it }
        }
    }
}

@Composable
fun FunctionGraphLab(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(FunctionGraphState()) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("مختبر رسم الدوال", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GraphFunctionKind.values().forEach { kind ->
                Button(enabled = state.kind != kind, onClick = { state = state.copy(kind = kind) }) {
                    Text(kind.label)
                }
            }
        }
        Canvas(Modifier.fillMaxWidth().height(230.dp)) {
            val left = size.width * 0.08f
            val right = size.width * 0.94f
            val top = size.height * 0.08f
            val bottom = size.height * 0.92f
            val mapX: (Double) -> Float = { (left + (it + 10.0) / 20.0 * (right - left)).toFloat() }
            val mapY: (Double) -> Float = { (bottom - (it + 10.0) / 20.0 * (bottom - top)).toFloat() }
            for (tick in -10..10 step 2) {
                val x = mapX(tick.toDouble())
                val y = mapY(tick.toDouble())
                drawLine(Color(0xFF34445B), Offset(x, top), Offset(x, bottom), 1f)
                drawLine(Color(0xFF34445B), Offset(left, y), Offset(right, y), 1f)
            }
            drawLine(Color(0xFFE7F0FF), Offset(mapX(0.0), top), Offset(mapX(0.0), bottom), 2f)
            drawLine(Color(0xFFE7F0FF), Offset(left, mapY(0.0)), Offset(right, mapY(0.0)), 2f)
            val path = Path()
            var started = false
            for (index in 0..240) {
                val x = -10.0 + 20.0 * index / 240.0
                val y = state.evaluate(x)
                if (y == null) {
                    started = false
                    continue
                }
                val point = Offset(mapX(x), mapY(y))
                if (!started) {
                    path.moveTo(point.x, point.y)
                    started = true
                } else {
                    path.lineTo(point.x, point.y)
                }
            }
            drawPath(path, Color(0xFF55D6C2), style = Stroke(3f))
        }
        Text("المعامل: ${String.format(Locale.US, "%.2f", state.coefficient)}")
        Slider(
            value = state.coefficient.toFloat(),
            onValueChange = { state = state.copy(coefficient = it.toDouble()) },
            valueRange = -5f..5f
        )
        Text("الإزاحة: ${String.format(Locale.US, "%.2f", state.offset)}")
        Slider(
            value = state.offset.toFloat(),
            onValueChange = { state = state.copy(offset = it.toDouble()) },
            valueRange = -10f..10f
        )
        Text(
            when (state.kind) {
                GraphFunctionKind.LINEAR -> "ص = أ س + ب"
                GraphFunctionKind.QUADRATIC -> "ص = أ س² + ب"
                GraphFunctionKind.SINE -> "ص = أ جا(س) + ب"
                GraphFunctionKind.RECIPROCAL -> "ص = أ ÷ س + ب"
            }
        )
    }
}
