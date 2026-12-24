package com.studymaster.ai.learning

import kotlin.math.sqrt

/** A lightweight, deterministic reading session. Rendering is supplied by the UI layer. */
data class InteractiveStudyBookSession(
    val bookId: String,
    val pageCount: Int,
    val pageIndex: Int = 0,
    val zoom: Float = 1f,
    val lowPowerMode: Boolean = false,
    val activeModelId: String? = null
) {
    init {
        require(bookId.isNotBlank())
        require(pageCount > 0)
        require(pageIndex in 0 until pageCount)
        require(zoom.isFinite() && zoom in MIN_ZOOM..MAX_ZOOM)
        require(activeModelId == null || activeModelId.isNotBlank())
    }

    fun nextPage(): InteractiveStudyBookSession = copy(pageIndex = (pageIndex + 1).coerceAtMost(pageCount - 1))
    fun previousPage(): InteractiveStudyBookSession = copy(pageIndex = (pageIndex - 1).coerceAtLeast(0))
    fun goToPage(oneBasedPage: Int): InteractiveStudyBookSession {
        require(oneBasedPage in 1..pageCount)
        return copy(pageIndex = oneBasedPage - 1)
    }
    fun zoomBy(factor: Float): InteractiveStudyBookSession {
        require(factor.isFinite() && factor > 0f)
        return copy(zoom = (zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM))
    }
    fun selectModel(modelId: String?): InteractiveStudyBookSession {
        require(modelId == null || modelId.isNotBlank())
        return copy(activeModelId = modelId)
    }

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 4f
    }
}

data class CircuitWire(val first: String, val second: String) {
    init {
        require(first.isNotBlank() && second.isNotBlank() && first != second)
    }
}

data class CircuitSimulationInput(
    val wires: List<CircuitWire>,
    val switchClosed: Boolean,
    val voltageVolts: Double,
    val resistanceOhms: Double
)

data class CircuitSimulationResult(
    val isComplete: Boolean,
    val bulbLit: Boolean,
    val currentAmps: Double,
    val explanation: String
)

/**
 * Safe ideal-circuit model. A bulb lights only when both bulb terminals connect
 * to opposite battery terminals and the switch path is closed.
 */
object ElectricCircuitSimulator {
    const val BATTERY_POSITIVE = "battery+"
    const val BATTERY_NEGATIVE = "battery-"
    const val BULB_LEFT = "bulb-left"
    const val BULB_RIGHT = "bulb-right"
    const val SWITCH_LEFT = "switch-left"
    const val SWITCH_RIGHT = "switch-right"

    fun evaluate(input: CircuitSimulationInput): CircuitSimulationResult {
        require(input.voltageVolts.isFinite() && input.voltageVolts >= 0.0)
        require(input.resistanceOhms.isFinite() && input.resistanceOhms > 0.0)
        val graph = mutableMapOf<String, MutableSet<String>>()
        fun connect(a: String, b: String) {
            graph.getOrPut(a) { mutableSetOf() }.add(b)
            graph.getOrPut(b) { mutableSetOf() }.add(a)
        }
        input.wires.forEach { connect(it.first, it.second) }
        if (input.switchClosed) connect(SWITCH_LEFT, SWITCH_RIGHT)

        val positiveToBulb = reachable(graph, BATTERY_POSITIVE, BULB_LEFT)
        val bulbToNegative = reachable(graph, BULB_RIGHT, BATTERY_NEGATIVE)
        val positiveToSwitch = reachable(graph, BATTERY_POSITIVE, SWITCH_LEFT)
        val switchToBulb = reachable(graph, SWITCH_RIGHT, BULB_LEFT) ||
            reachable(graph, SWITCH_RIGHT, BULB_RIGHT)
        val hasSwitchInCircuit = positiveToSwitch && switchToBulb
        val complete = positiveToBulb && bulbToNegative && input.switchClosed && hasSwitchInCircuit
        return if (complete) {
            CircuitSimulationResult(
                isComplete = true,
                bulbLit = true,
                currentAmps = input.voltageVolts / input.resistanceOhms,
                explanation = "الدائرة مغلقة: يمر التيار في النموذج الافتراضي ويضيء المصباح."
            )
        } else {
            val reason = when {
                !input.switchClosed -> "المفتاح مفتوح؛ أغلقه لإكمال الدائرة."
                !positiveToBulb || !bulbToNegative -> "يوجد سلك غير موصول أو مسار غير مكتمل."
                else -> "تحقق من توصيل المفتاح ضمن مسار الدائرة."
            }
            CircuitSimulationResult(false, false, 0.0, reason)
        }
    }

    private fun reachable(graph: Map<String, Set<String>>, start: String, target: String): Boolean {
        val visited = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            if (node == target) return true
            if (visited.add(node)) graph[node].orEmpty().forEach { if (it !in visited) queue.add(it) }
        }
        return false
    }
}

data class GeometryMeasurement(val perimeter: Double, val area: Double, val diagonal: Double)

/** Basic safe geometry activities for interactive school lessons. */
object InteractiveGeometryLab {
    fun rectangle(width: Double, height: Double): GeometryMeasurement {
        require(width.isFinite() && height.isFinite() && width > 0.0 && height > 0.0)
        return GeometryMeasurement(
            perimeter = 2.0 * (width + height),
            area = width * height,
            diagonal = sqrt(width * width + height * height)
        )
    }

    fun triangleArea(base: Double, height: Double): Double {
        require(base.isFinite() && height.isFinite() && base > 0.0 && height > 0.0)
        return base * height / 2.0
    }
}

enum class LessonActivityKind { CIRCUIT, GEOMETRY, CHEMISTRY_MODEL, BIOLOGY_MODEL, MAP_EXPLORATION, LANGUAGE_PRACTICE }

data class EmbeddedLessonActivity(
    val id: String,
    val subjectId: String,
    val title: String,
    val kind: LessonActivityKind,
    val supportedGrades: Set<String>,
    val sourceReference: String?,
    val isSimulation: Boolean = true
) {
    fun isValid(): Boolean = id.isNotBlank() && subjectId.isNotBlank() &&
        title.isNotBlank() && supportedGrades.isNotEmpty() &&
        supportedGrades.none { it.isBlank() } && (sourceReference == null || sourceReference.isNotBlank())
    fun isVisibleFor(grade: String): Boolean = isValid() && grade in supportedGrades
}
