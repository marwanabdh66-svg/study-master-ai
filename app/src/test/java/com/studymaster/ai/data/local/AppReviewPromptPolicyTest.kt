package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppReviewPromptPolicyTest {
    @Test
    fun firstPromptIsScheduledExactlySevenDaysAfterFirstUse() {
        val firstUse = 1_000_000L
        assertEquals(firstUse + 7L * 24L * 60L * 60L * 1000L, AppReviewPromptPolicy.firstPromptAt(firstUse))
    }

    @Test
    fun promptDoesNotShowBeforeSevenDaysAndShowsAtDeadline() {
        val firstUse = 10_000L
        val deadline = AppReviewPromptPolicy.firstPromptAt(firstUse)
        assertFalse(AppReviewPromptPolicy.shouldShow(deadline - 1, deadline, completed = false))
        assertTrue(AppReviewPromptPolicy.shouldShow(deadline, deadline, completed = false))
    }

    @Test
    fun completedReviewNeverShowsAgain() {
        val deadline = 100L
        assertFalse(AppReviewPromptPolicy.shouldShow(1_000L, deadline, completed = true))
    }

    @Test
    fun laterDefersPromptForAnotherSevenDays() {
        val now = 50_000L
        val next = AppReviewPromptPolicy.postponeUntil(now)
        assertEquals(now + 7L * 24L * 60L * 60L * 1000L, next)
        assertFalse(AppReviewPromptPolicy.shouldShow(next - 1, next, completed = false))
        assertTrue(AppReviewPromptPolicy.shouldShow(next, next, completed = false))
    }
}
