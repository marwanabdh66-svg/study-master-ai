package com.studymaster.ai.learning

data class StudyTask(
    val id: String,
    val subjectName: String,
    val estimatedMinutes: Int,
    val priority: Int,
    val dueAtEpochMillis: Long?,
    val isCompleted: Boolean = false
)

data class PlannedStudyBlock(
    val taskId: String,
    val subjectName: String,
    val allocatedMinutes: Int,
    val isPartial: Boolean
)

object StudyPlanner {
    /**
     * Allocates the available study time to unfinished tasks, prioritizing
     * higher priority and nearer deadlines. It never invents time beyond budget.
     */
    fun plan(tasks: List<StudyTask>, availableMinutes: Int): List<PlannedStudyBlock> {
        require(availableMinutes >= 0) { "availableMinutes must be non-negative" }
        require(tasks.all {
            it.id.isNotBlank() && it.subjectName.isNotBlank() &&
                it.estimatedMinutes > 0 && it.priority in 1..5
        }) { "tasks contain invalid data" }
        require(tasks.map { it.id }.distinct().size == tasks.size) { "task IDs must be unique" }

        var remaining = availableMinutes
        val ordered = tasks.filterNot { it.isCompleted }.sortedWith(
            compareByDescending<StudyTask> { it.priority }
                .thenBy { it.dueAtEpochMillis ?: Long.MAX_VALUE }
                .thenBy { it.subjectName }
        )
        val blocks = mutableListOf<PlannedStudyBlock>()
        for (task in ordered) {
            if (remaining == 0) break
            val allocated = minOf(task.estimatedMinutes, remaining)
            blocks += PlannedStudyBlock(
                taskId = task.id,
                subjectName = task.subjectName,
                allocatedMinutes = allocated,
                isPartial = allocated < task.estimatedMinutes
            )
            remaining -= allocated
        }
        return blocks
    }
}
