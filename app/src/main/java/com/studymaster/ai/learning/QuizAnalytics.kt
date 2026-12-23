package com.studymaster.ai.learning

data class SubjectPerformance(
    val institutionId: String,
    val subjectId: String,
    val attempts: Int,
    val averagePercentage: Int,
    val bestPercentage: Int,
    val latestPercentage: Int,
    val improvement: Int
)

object QuizAnalytics {
    fun summarize(attempts: List<QuizAttemptSnapshot>): List<SubjectPerformance> {
        require(attempts.all {
            it.attemptId.isNotBlank() && it.institutionId.isNotBlank() && it.subjectId.isNotBlank() &&
                it.percentage in 0..100 && it.submittedAtEpochMillis >= 0
        }) { "invalid quiz attempt" }
        require(attempts.map { it.attemptId }.distinct().size == attempts.size) {
            "attempt IDs must be unique"
        }
        return attempts.groupBy { it.institutionId to it.subjectId }.map { (identity, records) ->
            val (institutionId, subjectId) = identity
            val chronological = records.sortedBy { it.submittedAtEpochMillis }
            val latest = chronological.last().percentage
            val first = chronological.first().percentage
            SubjectPerformance(
                institutionId = institutionId,
                subjectId = subjectId,
                attempts = records.size,
                averagePercentage = records.sumOf { it.percentage } / records.size,
                bestPercentage = records.maxOf { it.percentage },
                latestPercentage = latest,
                improvement = latest - first
            )
        }.sortedWith(compareByDescending<SubjectPerformance> { it.averagePercentage }.thenBy { it.institutionId }.thenBy { it.subjectId })
    }
}

data class QuizAttemptSnapshot(
    val attemptId: String,
    val institutionId: String,
    val subjectId: String,
    val percentage: Int,
    val submittedAtEpochMillis: Long
)
