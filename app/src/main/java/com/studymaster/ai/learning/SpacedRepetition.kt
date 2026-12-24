package com.studymaster.ai.learning

data class ReviewSchedule(
    val repetitionCount: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val dueAtEpochMillis: Long = 0L
)

object SpacedRepetition {
    private const val DAY_MILLIS = 86_400_000L

    /**
     * Quality follows the SM-2 scale: 0 (complete blackout) through 5 (perfect).
     * A failed recall resets the interval; successful recall expands it.
     */
    fun review(
        previous: ReviewSchedule,
        quality: Int,
        reviewedAtEpochMillis: Long
    ): ReviewSchedule {
        require(quality in 0..5) { "quality must be between 0 and 5" }
        require(reviewedAtEpochMillis >= 0) { "review time must be non-negative" }
        require(previous.repetitionCount in 0 until Int.MAX_VALUE && previous.intervalDays >= 0) {
            "previous repetition state must be non-negative"
        }
        require(previous.easeFactor.isFinite() && previous.easeFactor >= 1.3) {
            "previous ease factor is invalid"
        }
        require(previous.dueAtEpochMillis >= 0) { "previous due date must be non-negative" }

        val easeAdjustment = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
        val newEase = (previous.easeFactor + easeAdjustment).coerceAtLeast(1.3)
        val repetitions: Int
        val interval: Int

        if (quality < 3) {
            repetitions = 0
            interval = 1
        } else {
            repetitions = previous.repetitionCount + 1
            interval = when (repetitions) {
                1 -> 1
                2 -> 6
                else -> (previous.intervalDays * newEase).toInt().coerceAtLeast(1)
            }
        }

        val intervalMillis = interval.toLong() * DAY_MILLIS
        val dueAt = if (reviewedAtEpochMillis > Long.MAX_VALUE - intervalMillis) {
            Long.MAX_VALUE
        } else {
            reviewedAtEpochMillis + intervalMillis
        }
        return ReviewSchedule(
            repetitionCount = repetitions,
            intervalDays = interval,
            easeFactor = newEase,
            dueAtEpochMillis = dueAt
        )
    }
}
