package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class CircuitLabState(
    val wiresConnected: Boolean = true,
    val switchClosed: Boolean = false,
    val voltage: Double = 6.0,
    val resistance: Double = 3.0
) {
    fun isValid(): Boolean =
        voltage.isFinite() && voltage in 0.0..24.0 &&
            resistance.isFinite() && resistance in 1.0..100.0

    fun currentAmps(): Double {
        require(isValid()) { "invalid circuit values" }
        return if (wiresConnected && switchClosed) voltage / resistance else 0.0
    }

    fun bulbIsLit(): Boolean = currentAmps() > 0.0

    fun toggleSwitch(): CircuitLabState = copy(switchClosed = !switchClosed)
    fun toggleWireConnection(): CircuitLabState = copy(wiresConnected = !wiresConnected)
    fun changeResistance(delta: Double): CircuitLabState {
        require(delta.isFinite()) { "invalid resistance adjustment" }
        return copy(resistance = (resistance + delta).coerceIn(1.0, 100.0))
    }
}

/** A safe, self-contained classroom circuit simulation; it never controls real hardware. */
@Composable
fun CircuitLessonLab(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(CircuitLabState()) }
    val lit = state.bulbIsLit()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("مختبر الدائرة الكهربائية", style = MaterialTheme.typography.titleMedium)
        Canvas(Modifier.fillMaxWidth().height(190.dp)) {
            val left = size.width * 0.18f
            val right = size.width * 0.82f
            val top = size.height * 0.22f
            val bottom = size.height * 0.78f
            val wireColor = if (state.wiresConnected) Color(0xFF58C8D8) else Color(0xFF8B91A0)
            drawLine(wireColor, Offset(left, top), Offset(size.width * 0.43f, top), 5f)
            drawLine(wireColor, Offset(size.width * 0.57f, top), Offset(right, top), 5f)
            drawLine(wireColor, Offset(left, bottom), Offset(right, bottom), 5f)
            if (state.wiresConnected) {
                drawLine(wireColor, Offset(left, top), Offset(left, bottom), 5f)
            } else {
                drawLine(wireColor, Offset(left, top), Offset(left, size.height * 0.44f), 5f)
                drawLine(wireColor, Offset(left, size.height * 0.56f), Offset(left, bottom), 5f)
            }
            drawLine(wireColor, Offset(right, top), Offset(right * 0.92f, top + 22f), 5f)
            drawLine(wireColor, Offset(right * 0.92f, top + 22f), Offset(right, top + 44f), 5f)
            drawLine(wireColor, Offset(right, top + 44f), Offset(right, bottom), 5f)
            drawLine(Color(0xFFE8C66A), Offset(left - 13f, size.height * 0.43f), Offset(left + 13f, size.height * 0.43f), 5f)
            drawLine(Color(0xFFE8C66A), Offset(left - 22f, size.height * 0.56f), Offset(left + 22f, size.height * 0.56f), 3f)
            val bulbCenter = Offset(right, (top + bottom) / 2f)
            drawCircle(if (lit) Color(0xFFFFD54F) else Color(0xFF6F7785), 24f, bulbCenter)
            drawCircle(if (lit) Color(0xFFFFF0A6) else Color(0xFFB4BAC4), 24f, bulbCenter, style = Stroke(3f))
            if (state.switchClosed) {
                drawLine(Color(0xFF72D69B), Offset(size.width * 0.43f, top), Offset(size.width * 0.57f, top), 6f)
            } else {
                drawLine(Color(0xFFFF9D71), Offset(size.width * 0.43f, top), Offset(size.width * 0.55f, top - 25f), 6f)
            }
        }
        Text(if (lit) "المصباح مضيء — الدائرة مكتملة" else "المصباح مطفأ — افحص المفتاح والأسلاك")
        Text("التيار: %.2f أمبير   |   الجهد: %.1f فولت   |   المقاومة: %.1f أوم".format(
            state.currentAmps(), state.voltage, state.resistance
        ))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { state = state.toggleSwitch() }) {
                Text(if (state.switchClosed) "فتح المفتاح" else "إغلاق المفتاح")
            }
            Button(onClick = { state = state.toggleWireConnection() }) {
                Text(if (state.wiresConnected) "فصل سلك" else "توصيل السلك")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { state = state.changeResistance(-1.0) }) { Text("تقليل المقاومة") }
            Button(onClick = { state = state.changeResistance(1.0) }) { Text("زيادة المقاومة") }
        }
    }
}
