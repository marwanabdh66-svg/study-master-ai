package com.studymaster.ai.learning

import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionDialogueTest {
    @Test
    fun motivationAcknowledgesCompletedWork() {
        val reply = CompanionDialogue.reply(CompanionDialogueTopic.MOTIVATION, "مروان", 3, 0)
        assertTrue(reply.contains("مروان"))
        assertTrue(reply.contains("3"))
    }

    @Test
    fun motivationSuggestsSmallStartWhenNoTasks() {
        val reply = CompanionDialogue.reply(CompanionDialogueTopic.MOTIVATION, "", 0, 0)
        assertTrue(reply.contains("عشر دقائق"))
        assertTrue(reply.contains("صديقي"))
    }

    @Test
    fun focusAndPlanProvideActionableSteps() {
        assertTrue(CompanionDialogue.reply(CompanionDialogueTopic.FOCUS, "طالب", 0, 0).contains("25 دقيقة"))
        assertTrue(CompanionDialogue.reply(CompanionDialogueTopic.STUDY_PLAN, "طالب", 0, 0).contains("حل سؤالين"))
    }

    @Test
    fun celebrationUsesCurrentStreakAndClampsNegativeValues() {
        val reply = CompanionDialogue.reply(CompanionDialogueTopic.CELEBRATION, "طالب", -2, 7)
        assertTrue(reply.contains("7 يوماً"))
        val noProgress = CompanionDialogue.reply(CompanionDialogueTopic.CELEBRATION, "طالب", -2, -1)
        assertTrue(noProgress.contains("أول إنجاز"))
    }

    @Test
    fun reviewGuidanceTurnsMistakesIntoRepeatableSteps() {
        val reply = CompanionDialogue.reply(CompanionDialogueTopic.REVIEW_MISTAKES, "طالب", 0, 0)
        assertTrue(reply.contains("الخطأ فرصة"))
        assertTrue(reply.contains("أعد حله"))
    }

    @Test
    fun restGuidanceEncouragesHealthyBreakWithoutGuilt() {
        val reply = CompanionDialogue.reply(CompanionDialogueTopic.REST_BREAK, "طالب", 0, 0)
        assertTrue(reply.contains("استراحة قصيرة"))
        assertTrue(reply.contains("ليست تقصيراً"))
    }
    @Test
    fun studentNameIsTrimmedBoundedAndControlCharactersAreRemoved() {
        val reply = CompanionDialogue.reply(
            CompanionDialogueTopic.MOTIVATION,
            "  طالب" + 10.toChar() + "ممتاز  ",
            0,
            0
        )
        assertTrue(reply.startsWith("يا طالبممتاز،"))
        val longName = "أ".repeat(100)
        val boundedReply = CompanionDialogue.reply(CompanionDialogueTopic.FOCUS, longName, 0, 0)
        assertTrue(boundedReply.contains("أ".repeat(40)))
        assertTrue(!boundedReply.contains("أ".repeat(41)))
    }
}
