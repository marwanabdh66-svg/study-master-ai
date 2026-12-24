package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class StudyReminderTimePolicyTest {
    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun schedulesTodayWhenReminderTimeIsStillAhead() {
        val now = Calendar.getInstance(utc).apply {
            set(2026, Calendar.JANUARY, 10, 8, 15, 20)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val next = Calendar.getInstance(utc).apply { timeInMillis = StudyReminderTimePolicy.nextTriggerAtMillis(now, 18, 30, utc) }
        assertEquals(10, next.get(Calendar.DAY_OF_MONTH))
        assertEquals(18, next.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, next.get(Calendar.MINUTE))
        assertEquals(0, next.get(Calendar.SECOND))
    }

    @Test
    fun schedulesTomorrowWhenReminderTimeHasPassed() {
        val now = Calendar.getInstance(utc).apply {
            set(2026, Calendar.JANUARY, 10, 19, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val next = Calendar.getInstance(utc).apply { timeInMillis = StudyReminderTimePolicy.nextTriggerAtMillis(now, 18, 30, utc) }
        assertEquals(11, next.get(Calendar.DAY_OF_MONTH))
        assertEquals(18, next.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, next.get(Calendar.MINUTE))
    }

    @Test
    fun exactCurrentMinuteMovesToTomorrowAndNeverSchedulesInThePast() {
        val now = Calendar.getInstance(utc).apply {
            set(2026, Calendar.JANUARY, 10, 18, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val nextAt = StudyReminderTimePolicy.nextTriggerAtMillis(now, 18, 30, utc)
        assertTrue(nextAt > now)
        val next = Calendar.getInstance(utc).apply { timeInMillis = nextAt }
        assertEquals(11, next.get(Calendar.DAY_OF_MONTH))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidHour() {
        StudyReminderTimePolicy.nextTriggerAtMillis(0L, 24, 0, utc)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidMinute() {
        StudyReminderTimePolicy.nextTriggerAtMillis(0L, 12, 60, utc)
    }
}
