package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimedQuizSessionTest {
    private val session = TimedQuizSession("session-1", "sanaa-university", 10_000L, 60L)

    @Test fun calculatesRemainingSeconds() {
        assertEquals(60L, session.remainingSeconds(10_000L))
        assertEquals(30L, session.remainingSeconds(40_000L))
        assertEquals(0L, session.remainingSeconds(70_000L))
    }

    @Test fun remainingTimeRoundingDoesNotOverflowNearLongMaximum() {
        val duration = Long.MAX_VALUE / 1000L
        val longSession = TimedQuizSession("long", "institution", 0L, duration)
        assertEquals(duration, longSession.remainingSeconds(0L))
    }

    @Test fun expiresAtDeadline() {
        assertFalse(session.isExpired(69_999L))
        assertTrue(session.isExpired(70_000L))
        assertTrue(session.canSubmit(69_999L))
        assertFalse(session.canSubmit(70_000L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOverflowingDuration() {
        TimedQuizSession("s", "institution", 0L, Long.MAX_VALUE)
    }
}
