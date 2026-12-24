package com.studymaster.ai.learning

data class StudyTimeWindow(val dayOfWeek: Int, val startMinute: Int, val endMinute: Int) {
    fun isValid(): Boolean = dayOfWeek in 1..7 && startMinute in 0 until 1440 &&
        endMinute in 1..1440 && endMinute > startMinute
}

data class SchedulableStudyTask(
    val id: String,
    val title: String,
    val estimatedMinutes: Int,
    val priority: Int,
    val dueAtEpochMillis: Long? = null,
    val completed: Boolean = false
)

data class StudyScheduleBlock(
    val taskId: String,
    val title: String,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
    val isPartial: Boolean
) {
    val durationMinutes: Int get() = endMinute - startMinute
}

/** Deterministic weekly scheduler; it never creates overlapping blocks or exceeds a window. */
object WeeklyStudyScheduleEngine {
    fun create(
        tasks: List<SchedulableStudyTask>,
        windows: List<StudyTimeWindow>,
        breakMinutes: Int = 5
    ): List<StudyScheduleBlock> {
        require(breakMinutes in 0..60)
        require(tasks.all {
            it.id.isNotBlank() && it.title.isNotBlank() &&
                it.estimatedMinutes in 1..1440 && it.priority in 1..5 &&
                (it.dueAtEpochMillis == null || it.dueAtEpochMillis >= 0)
        })
        require(tasks.map { it.id }.distinct().size == tasks.size) { "task IDs must be unique" }
        require(windows.all { it.isValid() }) { "invalid study time window" }
        require(windows.groupBy { it.dayOfWeek }.values.all { dayWindows ->
            dayWindows.sortedBy { it.startMinute }.zipWithNext().all { (a, b) -> a.endMinute <= b.startMinute }
        }) { "study time windows overlap" }

        val remaining = tasks.filterNot { it.completed }
            .sortedWith(compareByDescending<SchedulableStudyTask> { it.priority }
                .thenBy { it.dueAtEpochMillis ?: Long.MAX_VALUE }
                .thenBy { it.id })
            .associate { it.id to it.estimatedMinutes }.toMutableMap()
        val taskById = tasks.associateBy { it.id }
        val blocks = mutableListOf<StudyScheduleBlock>()

        windows.sortedWith(compareBy<StudyTimeWindow> { it.dayOfWeek }.thenBy { it.startMinute })
            .forEach { window ->
                var cursor = window.startMinute
                while (cursor < window.endMinute) {
                    val nextTask = remaining.entries.firstOrNull { it.value > 0 } ?: break
                    val task = taskById.getValue(nextTask.key)
                    val available = window.endMinute - cursor
                    val allocated = minOf(nextTask.value, available)
                    if (allocated <= 0) break
                    blocks += StudyScheduleBlock(
                        taskId = task.id,
                        title = task.title,
                        dayOfWeek = window.dayOfWeek,
                        startMinute = cursor,
                        endMinute = cursor + allocated,
                        isPartial = allocated < nextTask.value
                    )
                    remaining[task.id] = nextTask.value - allocated
                    cursor += allocated
                    if (cursor < window.endMinute && remaining.values.any { it > 0 }) {
                        cursor = (cursor + breakMinutes).coerceAtMost(window.endMinute)
                    }
                }
            }
        return blocks
    }
}
