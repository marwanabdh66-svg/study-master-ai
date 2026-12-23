package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class QuizAnalyticsTest {
    @Test fun summarizesBySubjectAndChronologicalProgress() {
        val result = QuizAnalytics.summarize(listOf(
            QuizAttemptSnapshot("a", "uni-a", "math", 40, 100),
            QuizAttemptSnapshot("b", "uni-a", "math", 80, 200),
            QuizAttemptSnapshot("c", "uni-a", "biology", 90, 150)
        ))
        assertEquals("biology", result.first().subjectId)
        val math = result.single { it.subjectId == "math" }
        assertEquals(2, math.attempts)
        assertEquals(60, math.averagePercentage)
        assertEquals(80, math.bestPercentage)
        assertEquals(80, math.latestPercentage)
        assertEquals(40, math.improvement)
    }

    @Test fun keepsSameSubjectSeparateAcrossInstitutions() {
        val result = QuizAnalytics.summarize(listOf(
            QuizAttemptSnapshot("a", "uni-a", "math", 90, 100),
            QuizAttemptSnapshot("b", "uni-b", "math", 30, 200)
        ))
        assertEquals(2, result.size)
        assertEquals(setOf("uni-a", "uni-b"), result.map { it.institutionId }.toSet())
        assertEquals(setOf(90, 30), result.map { it.averagePercentage }.toSet())
    }

    @Test fun returnsEmptyForNoAttempts() {
        assertEquals(emptyList<SubjectPerformance>(), QuizAnalytics.summarize(emptyList()))
    }
}
