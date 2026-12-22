package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizAndPlannerTest {
    @Test
    fun quizReportsCorrectIncorrectAndUnansweredCounts() {
        val questions = listOf(
            QuizQuestion("q1", "ye-univ-sanaa", "math", "1+1?", listOf("1", "2"), 1),
            QuizQuestion("q2", "ye-univ-sanaa", "math", "2+2?", listOf("3", "4"), 1),
            QuizQuestion("q3", "ye-univ-sanaa", "math", "3+3?", listOf("5", "6"), 1)
        )
        val result = QuizScoring.evaluate(
            "ye-univ-sanaa", questions,
            listOf(QuizAnswer("q1", 1), QuizAnswer("q2", 0))
        )
        assertEquals(3, result.totalQuestions)
        assertEquals(1, result.correctAnswers)
        assertEquals(1, result.incorrectAnswers)
        assertEquals(1, result.unansweredQuestions)
        assertEquals(33, result.percentage)
    }

    @Test(expected = IllegalArgumentException::class)
    fun quizRejectsMixedInstitutionQuestions() {
        QuizScoring.evaluate(
            "ye-univ-sanaa",
            listOf(QuizQuestion("q1", "ye-univ-aden", "bio", "Q?", listOf("A", "B"), 0)),
            emptyList()
        )
    }

    @Test
    fun failedReviewResetsRepetitionAndSchedulesTomorrow() {
        val result = SpacedRepetition.review(
            ReviewSchedule(repetitionCount = 4, intervalDays = 20),
            quality = 1,
            reviewedAtEpochMillis = 1_000L
        )
        assertEquals(0, result.repetitionCount)
        assertEquals(1, result.intervalDays)
        assertEquals(86_401_000L, result.dueAtEpochMillis)
    }

    @Test
    fun plannerNeverExceedsAvailableMinutesAndSkipsCompletedTasks() {
        val tasks = listOf(
            StudyTask("a", "رياضيات", 60, 5, 100),
            StudyTask("b", "علوم", 30, 3, 200),
            StudyTask("c", "إنجليزي", 20, 5, 50, isCompleted = true)
        )
        val plan = StudyPlanner.plan(tasks, 45)
        assertEquals(45, plan.sumOf { it.allocatedMinutes })
        assertEquals("a", plan.first().taskId)
        assertTrue(plan.none { it.taskId == "c" })
        assertTrue(plan.last().isPartial)
    }
}
