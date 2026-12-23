package com.studymaster.ai.learning

data class TimedQuizSession(
    val sessionId: String,
    val institutionId: String,
    val startedAtEpochMillis: Long,
    val durationSeconds: Long
) {
    init {
        require(sessionId.isNotBlank())
        require(institutionId.isNotBlank())
        require(startedAtEpochMillis >= 0)
        require(durationSeconds in 1..(Long.MAX_VALUE / 1000L))
        require(startedAtEpochMillis <= Long.MAX_VALUE - durationSeconds * 1000L)
    }

    val deadlineEpochMillis: Long
        get() = startedAtEpochMillis + durationSeconds * 1000L

    fun remainingSeconds(nowEpochMillis: Long): Long {
        require(nowEpochMillis >= 0)
        val remainingMillis = (deadlineEpochMillis - nowEpochMillis).coerceAtLeast(0L)
        return remainingMillis / 1000L + if (remainingMillis % 1000L == 0L) 0L else 1L
    }

    fun isExpired(nowEpochMillis: Long): Boolean = nowEpochMillis >= deadlineEpochMillis

    fun canSubmit(nowEpochMillis: Long): Boolean = !isExpired(nowEpochMillis)
}
