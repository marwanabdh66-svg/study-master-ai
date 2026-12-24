package com.studymaster.ai.learning

import org.junit.Assert.*
import org.junit.Test

class SpacedRepetitionSafetyTest {
    @Test fun failedRecallResetsIntervalAndSuccessfulRecallExpandsIt() {
        val failed = SpacedRepetition.review(ReviewSchedule(4, 30, 2.3, 0), 1, 1000)
        assertEquals(0, failed.repetitionCount)
        assertEquals(1, failed.intervalDays)
        val first = SpacedRepetition.review(ReviewSchedule(), 5, 1000)
        assertEquals(1, first.repetitionCount)
        assertEquals(1, first.intervalDays)
    }

    @Test fun dueDateSaturatesInsteadOfOverflowing() {
        val result = SpacedRepetition.review(
            ReviewSchedule(repetitionCount = 2, intervalDays = 365, easeFactor = 2.5),
            5,
            Long.MAX_VALUE - 100
        )
        assertEquals(Long.MAX_VALUE, result.dueAtEpochMillis)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidPreviousEaseFactor() {
        SpacedRepetition.review(ReviewSchedule(easeFactor = Double.NaN), 4, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsRepetitionCounterOverflow() {
        SpacedRepetition.review(
            ReviewSchedule(repetitionCount = Int.MAX_VALUE, intervalDays = 1),
            5,
            0
        )
    }
}
