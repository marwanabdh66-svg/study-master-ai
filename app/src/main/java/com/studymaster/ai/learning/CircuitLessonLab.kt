package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.Slider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class CircuitLabState(
    val wiresConnected: Boolean = true,
    val switchClosed: Boolean = false,
    val voltage: Double = 6.0,
    val resistance: Double = 3.0,
    val disconnectedWireIds: Set<Int> = emptySet()
) {
    fun isValid(): Boolean =
        voltage.isFinite() && voltage in 0.0..24.0 &&
            resistance.isFinite() && resistance in 1.0..100.0 && disconnectedWireIds.all { it in 1..3 }

    fun currentAmps(): Double {
        require(isValid()) { "invalid circuit values" }
        return if (wiresConnected && disconnectedWireIds.isEmpty() && switchClosed) voltage / resistance else 0.0
    }

    fun bulbIsLit(): Boolean = currentAmps() > 0.0

    fun toggleSwitch(): CircuitLabState = copy(switchClosed = !switchClosed)
    fun toggleWireConnection(): CircuitLabState = copy(wiresConnected = !wiresConnected)
    fun isWireConnected(wireId: Int): Boolean = wireId in 1..3 && wiresConnected && wireId !in disconnectedWireIds
    fun toggleWire(wireId: Int): CircuitLabState {
        require(wireId in 1..3) { "unknown wire" }
        val next = disconnectedWireIds.toMutableSet()
        if (!next.add(wireId)) next.remove(wireId)
        return copy(disconnectedWireIds = next)
    }
    fun changeResistance(delta: Double): CircuitLabState {
        require(delta.isFinite()) { "invalid resistance adjustment" }
        return copy(resistance = (resistance + delta).coerceIn(1.0, 100.0))
    }
}

/** A safe, self-contained classroom circuit simulation; it never controls real hardware. */
@Composable
fun CircuitLessonLab(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(CircuitLabState()) }
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var draggedWireId by remember { mutableStateOf<Int?>(null) }
    val lit = state.bulbIsLit()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("مختبر الدائرة الكهربائية", style = MaterialTheme.typography.titleMedium)
        Canvas(
            Modifier.fillMaxWidth().height(210.dp)
                .pointerInput(state) {
                    detectTapGestures { point ->
                        val nx = point.x / size.width
                        val ny = point.y / size.height
                        if (nx in 0.39f..0.61f && ny in 0.12f..0.32f) {
                            state = state.toggleSwitch()
                        }
                    }
                }
                .pointerInput(state) {
                    detectDragGestures(
                        onDragStart = { point ->
                            dragStart = point
                            val nx = point.x / size.width
                            val ny = point.y / size.height
                            draggedWireId = when {
                                nx in 0.18f..0.82f && kotlin.math.abs(ny - 0.22f) < 0.09f -> 1
                                ny in 0.22f..0.78f && kotlin.math.abs(nx - 0.18f) < 0.09f -> 2
                                nx in 0.18f..0.82f && kotlin.math.abs(ny - 0.78f) < 0.09f -> 3
                                else -> null
                            }
                        },
                        onDrag = { change, _ -> change.consume() },
                        onDragEnd = {
                            val start = dragStart
                            val selectedWire = draggedWireId
                            if (start != null && selectedWire != null) {
                                state = state.toggleWire(selectedWire)
                            }
                            dragStart = null
                            draggedWireId = null
                        },
                        onDragCancel = {
                            dragStart = null
                            draggedWireId = null
                        }
                    )
                }
        ) {
            val left = size.width * 0.18f
            val right = size.width * 0.82f
            val top = size.height * 0.22f
            val bottom = size.height * 0.78f
            val connectedColor = Color(0xFF58C8D8)
            val disconnectedColor = Color(0xFF8B91A0)
            val topWire = if (state.isWireConnected(1)) connectedColor else disconnectedColor
            val sideWire = if (state.isWireConnected(2)) connectedColor else disconnectedColor
            val bottomWire = if (state.isWireConnected(3)) connectedColor else disconnectedColor
            if (state.isWireConnected(1)) {
                drawLine(topWire, Offset(left, top), Offset(size.width * 0.43f, top), 5f)
                drawLine(topWire, Offset(size.width * 0.57f, top), Offset(right, top), 5f)
            } else {
                drawLine(topWire, Offset(left, top), Offset(size.width * 0.31f, top), 5f)
                drawLine(topWire, Offset(size.width * 0.37f, top), Offset(size.width * 0.43f, top), 5f)
                drawLine(topWire, Offset(size.width * 0.57f, top), Offset(size.width * 0.63f, top), 5f)
                drawLine(topWire, Offset(size.width * 0.69f, top), Offset(right, top), 5f)
            }
            if (state.isWireConnected(3)) {
                drawLine(bottomWire, Offset(left, bottom), Offset(right, bottom), 5f)
                drawLine(bottomWire, Offset(right, top), Offset(right, bottom), 5f)
            } else {
                drawLine(bottomWire, Offset(left, bottom), Offset(size.width * 0.43f, bottom), 5f)
                drawLine(bottomWire, Offset(size.width * 0.57f, bottom), Offset(right, bottom), 5f)
                drawLine(bottomWire, Offset(right, top), Offset(right, size.height * 0.43f), 5f)
                drawLine(bottomWire, Offset(right, size.height * 0.57f), Offset(right, bottom), 5f)
            }
            if (state.isWireConnected(2)) {
                drawLine(sideWire, Offset(left, top), Offset(left, bottom), 5f)
            } else {
                drawLine(sideWire, Offset(left, top), Offset(left, size.height * 0.44f), 5f)
                drawLine(sideWire, Offset(left, size.height * 0.56f), Offset(left, bottom), 5f)
            }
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
        Text("الأسلاك 1 و2 و3: ${(1..3).count(state::isWireConnected)} متصلة من 3")
        Text("التيار: %.2f أمبير   |   الجهد: %.1f فولت   |   المقاومة: %.1f أوم".format(
            state.currentAmps(), state.voltage, state.resistance
        ))
        Text("اسحب إصبعك على أي سلك لفصله أو إعادته، والمس المفتاح المرسوم لفتحه أو إغلاقه.")
        Text("قيمة المقاومة: %.1f أوم".format(state.resistance))
        Slider(
            value = state.resistance.toFloat(),
            onValueChange = { value ->
                state = state.copy(resistance = value.toDouble().coerceIn(1.0, 100.0))
            },
            valueRange = 1f..100f
        )
    }
}
