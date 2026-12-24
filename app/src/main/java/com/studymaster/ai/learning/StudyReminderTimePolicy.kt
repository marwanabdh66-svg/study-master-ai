package com.studymaster.ai.learning

import java.util.Calendar
import java.util.TimeZone

/** Deterministic local-time calculation for the daily study reminder. */
internal object StudyReminderTimePolicy {
    fun nextTriggerAtMillis(
        nowMillis: Long,
        hour: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        require(hour in 0..23) { "hour must be between 0 and 23" }
        require(minute in 0..59) { "minute must be between 0 and 59" }
        val now = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
    }
}
