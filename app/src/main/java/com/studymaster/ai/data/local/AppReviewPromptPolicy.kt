package com.studymaster.ai.data.local

/** Pure timing rules for the seven-day in-app review prompt. */
internal object AppReviewPromptPolicy {
    const val DELAY_MILLIS: Long = 7L * 24L * 60L * 60L * 1000L

    fun firstPromptAt(firstUseAtMillis: Long): Long = firstUseAtMillis + DELAY_MILLIS

    fun postponeUntil(nowMillis: Long): Long = nowMillis + DELAY_MILLIS

    fun shouldShow(nowMillis: Long, nextPromptAtMillis: Long, completed: Boolean): Boolean =
        !completed && nowMillis >= nextPromptAtMillis
}
