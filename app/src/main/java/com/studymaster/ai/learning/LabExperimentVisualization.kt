package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

enum class LabVisualKind {
    GEOMETRY, ELECTRIC_CIRCUIT, MOTION, FORCE_VECTOR, ENERGY, MOLECULES,
    DNA, CELL_MEMBRANE, VITAL_MONITOR, MECHANICAL_SYSTEM, MOTOR, STRUCTURE_BRIDGE, ALGORITHM_FLOW, ORBITAL_SYSTEM, MAP_SCALE, ECONOMIC_CHART, DEFENSIVE_NETWORK, EARTH_WEATHER,
    GENERAL_EXPERIMENT
}

fun labVisualKind(experimentId: String): LabVisualKind = when {
    experimentId.startsWith("math-") -> LabVisualKind.GEOMETRY
    experimentId == "physics-ohm" -> LabVisualKind.ELECTRIC_CIRCUIT
    experimentId == "physics-speed" -> LabVisualKind.MOTION
    experimentId == "physics-force" -> LabVisualKind.FORCE_VECTOR
    experimentId == "physics-energy" -> LabVisualKind.ENERGY
    experimentId.startsWith("chemistry-") -> LabVisualKind.MOLECULES
    experimentId == "biology-cell" -> LabVisualKind.CELL_MEMBRANE
    experimentId.startsWith("biology-") -> LabVisualKind.DNA
    experimentId.startsWith("medicine-") -> LabVisualKind.VITAL_MONITOR
    experimentId == "engineering-motor" -> LabVisualKind.MOTOR
    experimentId == "engineering-bridge" -> LabVisualKind.STRUCTURE_BRIDGE
    experimentId.startsWith("engineering-") -> LabVisualKind.MECHANICAL_SYSTEM
    experimentId.startsWith("computer-") -> LabVisualKind.ALGORITHM_FLOW
    experimentId.startsWith("astronomy-") -> LabVisualKind.ORBITAL_SYSTEM
    experimentId.startsWith("geography-") -> LabVisualKind.MAP_SCALE
    experimentId.startsWith("economics-") -> LabVisualKind.ECONOMIC_CHART
    experimentId.startsWith("cyber-") -> LabVisualKind.DEFENSIVE_NETWORK
    experimentId.startsWith("earth-") -> LabVisualKind.EARTH_WEATHER
    else -> LabVisualKind.GENERAL_EXPERIMENT
}

/** Domain-specific visual feedback that changes with the experiment sliders. */
@Composable
fun LabExperimentVisualization(
    spec: LabExperimentSpec,
    first: Float,
    second: Float,
    modifier: Modifier = Modifier
) {
    val kind = labVisualKind(spec.id)
    val firstRatio = ((first - spec.firstParameter.minimum) /
        (spec.firstParameter.maximum - spec.firstParameter.minimum)).coerceIn(0f, 1f)
    val secondRatio = ((second - spec.secondParameter.minimum) /
        (spec.secondParameter.maximum - spec.secondParameter.minimum)).coerceIn(0f, 1f)

    Canvas(modifier.fillMaxWidth().height(170.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val teal = Color(0xFF45D6C8)
        val gold = Color(0xFFFFC66D)
        val violet = Color(0xFFB59BFF)
        val pale = Color(0xFFE7F0FF)
        drawRect(Color(0xFF101A2B))
        when (kind) {
            LabVisualKind.GEOMETRY -> {
                if (spec.id == "math-triangle" || spec.id == "math-pythagoras") {
                    val path = Path().apply {
                        moveTo(w * 0.24f, h * 0.76f)
                        lineTo(w * (0.24f + 0.48f * firstRatio.coerceAtLeast(0.15f)), h * 0.76f)
                        lineTo(w * 0.24f, h * (0.76f - 0.52f * secondRatio.coerceAtLeast(0.15f)))
                        close()
                    }
                    drawPath(path, teal.copy(alpha = 0.22f))
                    drawPath(path, teal, style = Stroke(3f))
                } else {
                    val shape = Size(w * (0.25f + 0.5f * firstRatio), h * (0.2f + 0.45f * secondRatio))
                    val origin = Offset(w * 0.2f, h * 0.2f)
                    drawRect(gold.copy(alpha = 0.2f), origin, shape)
                    drawRect(gold, origin, shape, style = Stroke(3f))
                }
            }
            LabVisualKind.ELECTRIC_CIRCUIT -> {
                val left = w * 0.22f
                val right = w * 0.78f
                drawLine(teal, Offset(left, h * 0.3f), Offset(right, h * 0.3f), 4f)
                drawLine(teal, Offset(right, h * 0.3f), Offset(right, h * 0.72f), 4f)
                drawLine(teal, Offset(right, h * 0.72f), Offset(left, h * 0.72f), 4f)
                drawLine(teal, Offset(left, h * 0.72f), Offset(left, h * 0.3f), 4f)
                drawLine(gold, Offset(left - 10f, cy - 18f), Offset(left - 10f, cy + 18f), 5f)
                drawLine(gold, Offset(left + 3f, cy - 10f), Offset(left + 3f, cy + 10f), 3f)
                drawCircle(if (secondRatio > 0.08f) gold else pale, 15f + firstRatio * 9f, Offset(right, cy))
            }
            LabVisualKind.MOTION -> {
                drawLine(pale.copy(alpha = 0.5f), Offset(w * 0.12f, h * 0.76f), Offset(w * 0.88f, h * 0.76f), 3f)
                val x = w * (0.18f + 0.64f * firstRatio)
                drawRect(teal, Offset(x - 17f, h * 0.48f), Size(34f, 28f))
                drawCircle(gold, 6f, Offset(x - 9f, h * 0.78f))
                drawCircle(gold, 6f, Offset(x + 9f, h * 0.78f))
                drawLine(violet, Offset(w * 0.18f, h * 0.34f), Offset(x, h * 0.34f), 3f, cap = StrokeCap.Round)
            }
            LabVisualKind.FORCE_VECTOR -> {
                drawCircle(teal.copy(alpha = 0.25f), 25f + firstRatio * 25f, Offset(cx, cy))
                drawCircle(teal, 10f, Offset(cx, cy))
                val end = Offset(cx + w * (0.18f + 0.28f * secondRatio), cy - h * 0.25f)
                drawLine(gold, Offset(cx, cy), end, 7f, cap = StrokeCap.Round)
                drawLine(gold, end, Offset(end.x - 16f, end.y + 2f), 5f)
                drawLine(gold, end, Offset(end.x - 3f, end.y + 16f), 5f)
            }
            LabVisualKind.ENERGY -> {
                drawLine(pale.copy(alpha = 0.5f), Offset(w * 0.12f, h * 0.72f), Offset(w * 0.88f, h * 0.72f), 3f)
                val radius = 10f + 24f * secondRatio
                drawCircle(violet.copy(alpha = 0.2f), radius * 1.8f, Offset(cx, h * 0.45f))
                drawCircle(violet, radius, Offset(cx, h * 0.45f))
                drawLine(gold, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.82f, h * 0.18f), 2f)
            }
            LabVisualKind.MOLECULES -> {
                val radius = 11f + firstRatio * 10f
                val points = listOf(
                    Offset(cx, cy), Offset(cx - 52f, cy - 25f), Offset(cx + 52f, cy - 25f),
                    Offset(cx - 48f, cy + 34f), Offset(cx + 48f, cy + 34f)
                )
                for (index in 1 until points.size) drawLine(pale.copy(alpha = 0.7f), points[0], points[index], 4f)
                points.forEachIndexed { index, point ->
                    drawCircle(if (index == 0) violet else teal, if (index == 0) radius + 5f else radius, point)
                }
                drawCircle(gold, 5f + secondRatio * 8f, Offset(cx + 82f, cy - 48f))
            }
            LabVisualKind.DNA -> {
                val pathA = Path()
                val pathB = Path()
                for (step in 0..24) {
                    val y = h * 0.12f + h * 0.76f * step / 24f
                    val phase = step * 0.42f + firstRatio * 2f
                    val xA = cx + kotlin.math.sin(phase) * w * 0.2f
                    val xB = cx - kotlin.math.sin(phase) * w * 0.2f
                    if (step == 0) { pathA.moveTo(xA, y); pathB.moveTo(xB, y) }
                    else { pathA.lineTo(xA, y); pathB.lineTo(xB, y) }
                    if (step % 3 == 0) drawLine(gold.copy(alpha = 0.8f), Offset(xA, y), Offset(xB, y), 2f)
                }
                drawPath(pathA, teal, style = Stroke(4f))
                drawPath(pathB, violet, style = Stroke(4f))
            }
            LabVisualKind.CELL_MEMBRANE -> {
                drawCircle(teal.copy(alpha = 0.16f), h * 0.34f, Offset(cx, cy))
                drawCircle(teal, h * 0.34f, Offset(cx, cy), style = Stroke(5f))
                drawCircle(violet.copy(alpha = 0.65f), h * 0.13f, Offset(cx, cy))
                for (index in 0..10) {
                    val angle = index * (Math.PI / 5.5) + firstRatio * 0.8
                    val start = Offset(cx + kotlin.math.cos(angle).toFloat() * h * 0.39f, cy + kotlin.math.sin(angle).toFloat() * h * 0.39f)
                    val end = Offset(cx + kotlin.math.cos(angle).toFloat() * h * 0.27f, cy + kotlin.math.sin(angle).toFloat() * h * 0.27f)
                    drawCircle(gold, 4f + secondRatio * 4f, start)
                    drawLine(gold, start, end, 2.5f, cap = StrokeCap.Round)
                }
            }
            LabVisualKind.VITAL_MONITOR -> {
                drawLine(pale.copy(alpha = 0.35f), Offset(w * 0.08f, cy), Offset(w * 0.92f, cy), 1.5f)
                val path = Path().apply {
                    moveTo(w * 0.08f, cy)
                    lineTo(w * 0.28f, cy)
                    lineTo(w * 0.36f, h * (0.55f - 0.22f * firstRatio))
                    lineTo(w * 0.42f, h * (0.78f + 0.1f * secondRatio))
                    lineTo(w * 0.5f, h * 0.18f)
                    lineTo(w * 0.58f, cy)
                    lineTo(w * 0.92f, cy)
                }
                drawPath(path, teal, style = Stroke(4f, cap = StrokeCap.Round))
            }
            LabVisualKind.MECHANICAL_SYSTEM -> {
                drawLine(pale, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.82f, h * (0.68f - 0.32f * firstRatio)), 7f, cap = StrokeCap.Round)
                val pivot = Offset(cx, h * 0.72f)
                val triangle = Path().apply {
                    moveTo(pivot.x, pivot.y)
                    lineTo(pivot.x - 22f, h * 0.92f)
                    lineTo(pivot.x + 22f, h * 0.92f)
                    close()
                }
                drawPath(triangle, gold)
                drawCircle(teal, 24f + secondRatio * 8f, Offset(w * 0.28f, h * 0.38f), style = Stroke(5f))
                drawCircle(violet, 18f + firstRatio * 8f, Offset(w * 0.68f, h * 0.38f), style = Stroke(5f))
            }
            LabVisualKind.MOTOR -> {
                val rotorRadius = 24f + firstRatio * 18f
                drawCircle(violet.copy(alpha = 0.18f), rotorRadius * 1.8f, Offset(cx, cy))
                drawCircle(teal, rotorRadius, Offset(cx, cy), style = Stroke(5f))
                drawCircle(gold, 8f + secondRatio * 8f, Offset(cx, cy))
                for (index in 0..3) {
                    val angle = index * (Math.PI / 2.0) + firstRatio * Math.PI
                    val end = Offset(cx + kotlin.math.cos(angle).toFloat() * rotorRadius, cy + kotlin.math.sin(angle).toFloat() * rotorRadius)
                    drawLine(gold, Offset(cx, cy), end, 5f, cap = StrokeCap.Round)
                }
                drawLine(pale, Offset(w * 0.12f, h * 0.88f), Offset(w * 0.88f, h * 0.88f), 3f)
            }
            LabVisualKind.STRUCTURE_BRIDGE -> {
                val deckY = h * 0.62f
                val leftSupport = w * 0.2f
                val rightSupport = w * 0.8f
                drawLine(pale, Offset(leftSupport, deckY), Offset(rightSupport, deckY), 7f)
                val leftPier = Path().apply {
                    moveTo(leftSupport, deckY)
                    lineTo(leftSupport - 20f, h * 0.9f)
                    lineTo(leftSupport + 20f, h * 0.9f)
                    close()
                }
                val rightPier = Path().apply {
                    moveTo(rightSupport, deckY)
                    lineTo(rightSupport - 20f, h * 0.9f)
                    lineTo(rightSupport + 20f, h * 0.9f)
                    close()
                }
                drawPath(leftPier, teal)
                drawPath(rightPier, teal)
                val loadWidth = 18f + secondRatio * 30f
                drawRect(gold, Offset(cx - loadWidth / 2f, h * (0.2f + firstRatio * 0.08f)), Size(loadWidth, deckY - h * (0.2f + firstRatio * 0.08f)))
                drawLine(violet, Offset(leftSupport, h * 0.9f), Offset(rightSupport, h * 0.9f), 2f)
            }
            LabVisualKind.ECONOMIC_CHART -> {
                val principalHeight = h * 0.48f
                val interestHeight = h * (0.08f + secondRatio * 0.55f)
                drawRect(teal, Offset(w * 0.25f, h * 0.86f - principalHeight), Size(w * 0.18f, principalHeight))
                drawRect(gold, Offset(w * 0.57f, h * 0.86f - interestHeight), Size(w * 0.18f, interestHeight))
                drawLine(pale, Offset(w * 0.12f, h * 0.88f), Offset(w * 0.88f, h * 0.88f), 3f)
            }
            LabVisualKind.MAP_SCALE -> {
                for (index in 0..5) {
                    val x = w * (0.16f + index * 0.13f)
                    drawLine(pale.copy(alpha = 0.25f), Offset(x, h * 0.16f), Offset(x, h * 0.84f), 1.5f)
                    val y = h * (0.2f + index * 0.12f)
                    drawLine(pale.copy(alpha = 0.25f), Offset(w * 0.12f, y), Offset(w * 0.88f, y), 1.5f)
                }
                val route = Path().apply {
                    moveTo(w * 0.18f, h * 0.72f)
                    cubicTo(w * 0.3f, h * (0.2f + firstRatio * 0.2f), w * 0.65f, h * (0.8f - secondRatio * 0.35f), w * 0.82f, h * 0.28f)
                }
                drawPath(route, gold, style = Stroke(4f))
                drawCircle(teal, 8f, Offset(w * 0.18f, h * 0.72f))
                drawCircle(violet, 8f, Offset(w * 0.82f, h * 0.28f))
            }
            LabVisualKind.ORBITAL_SYSTEM -> {
                drawCircle(gold, 18f + secondRatio * 8f, Offset(cx, cy))
                drawOval(
                    color = pale.copy(alpha = 0.75f),
                    topLeft = Offset(cx - w * 0.34f, cy - h * (0.18f + firstRatio * 0.05f)),
                    size = Size(w * 0.68f, h * (0.36f + firstRatio * 0.1f)),
                    style = Stroke(2.5f)
                )
                val angle = firstRatio * Math.PI * 2.0
                val orbitX = cx + kotlin.math.cos(angle).toFloat() * w * 0.34f
                val orbitY = cy + kotlin.math.sin(angle).toFloat() * h * (0.18f + firstRatio * 0.05f)
                drawCircle(teal, 10f + secondRatio * 5f, Offset(orbitX, orbitY))
            }
            LabVisualKind.ALGORITHM_FLOW -> {
                val barCount = 7
                for (index in 0 until barCount) {
                    val normalized = ((index + 1).toFloat() / barCount)
                    val barHeight = h * (0.18f + normalized * (0.48f + firstRatio * 0.2f))
                    val x = w * (0.16f + index * 0.1f)
                    drawRect(
                        if (index.toFloat() / barCount < secondRatio) teal else violet,
                        Offset(x, h * 0.86f - barHeight),
                        Size(w * 0.065f, barHeight)
                    )
                }
                drawLine(gold, Offset(w * 0.12f, h * 0.88f), Offset(w * 0.9f, h * 0.88f), 3f)
            }
            LabVisualKind.DEFENSIVE_NETWORK -> {
                val nodes = listOf(
                    Offset(cx, h * 0.2f), Offset(w * 0.25f, h * 0.48f),
                    Offset(w * 0.75f, h * 0.48f), Offset(cx, h * 0.8f)
                )
                listOf(1 to 0, 2 to 0, 3 to 1, 3 to 2).forEach { (a, b) ->
                    drawLine(pale.copy(alpha = 0.7f), nodes[a], nodes[b], 3f)
                }
                nodes.forEachIndexed { index, point ->
                    drawCircle(if (index == 0) gold else teal, 13f + firstRatio * 5f, point)
                }
                drawCircle(violet, 9f + secondRatio * 10f, Offset(cx, cy))
            }
            LabVisualKind.EARTH_WEATHER -> {
                drawCircle(pale.copy(alpha = 0.9f), 25f, Offset(cx - 25f, h * 0.34f))
                drawCircle(pale.copy(alpha = 0.9f), 32f, Offset(cx + 5f, h * 0.3f))
                drawCircle(pale.copy(alpha = 0.9f), 22f, Offset(cx + 36f, h * 0.36f))
                for (index in 0..6) {
                    val x = w * (0.25f + index * 0.085f)
                    val length = 12f + 28f * secondRatio
                    drawLine(teal, Offset(x, h * 0.52f), Offset(x - 8f, h * 0.52f + length), 3f, cap = StrokeCap.Round)
                }
                drawLine(gold, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.82f, h * 0.84f), 3f)
            }
            LabVisualKind.GENERAL_EXPERIMENT -> {
                val beaker = Path().apply {
                    moveTo(w * 0.38f, h * 0.18f)
                    lineTo(w * 0.62f, h * 0.18f)
                    lineTo(w * 0.58f, h * 0.36f)
                    lineTo(w * 0.74f, h * 0.82f)
                    lineTo(w * 0.26f, h * 0.82f)
                    lineTo(w * 0.42f, h * 0.36f)
                    close()
                }
                drawPath(beaker, pale, style = Stroke(3f))
                drawRect(teal.copy(alpha = 0.55f), Offset(w * 0.31f, h * (0.58f - 0.25f * firstRatio)), Size(w * 0.38f, h * (0.24f + 0.25f * firstRatio)))
                drawCircle(gold, 6f + secondRatio * 8f, Offset(w * 0.5f, h * 0.46f))
            }
        }
    }
}
