package com.studymaster.ai.learning

data class StudyProgressSummary(
    val totalTasks: Int,
    val completedTasks: Int,
    val pendingTasks: Int,
    val completionPercentage: Int,
    val plannedMinutes: Int,
    val completedMinutes: Int
)

object StudyProgressAnalytics {
    fun summarize(tasks: List<StudyTask>): StudyProgressSummary {
        require(tasks.all {
            it.id.isNotBlank() && it.subjectName.isNotBlank() &&
                it.estimatedMinutes > 0 && it.priority in 1..5
        }) { "tasks contain invalid data" }
        require(tasks.map { it.id }.distinct().size == tasks.size) { "task IDs must be unique" }
        val completed = tasks.filter { it.isCompleted }
        val plannedMinutes = tasks.sumOf { it.estimatedMinutes.toLong() }
        val completedMinutes = completed.sumOf { it.estimatedMinutes.toLong() }
        require(plannedMinutes <= Int.MAX_VALUE && completedMinutes <= Int.MAX_VALUE) {
            "study duration total exceeds supported range"
        }
        return StudyProgressSummary(
            totalTasks = tasks.size,
            completedTasks = completed.size,
            pendingTasks = tasks.size - completed.size,
            completionPercentage = if (tasks.isEmpty()) 0 else (completed.size.toLong() * 100L / tasks.size).toInt(),
            plannedMinutes = plannedMinutes.toInt(),
            completedMinutes = completedMinutes.toInt()
        )
    }
}
