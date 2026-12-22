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

    @Test fun returnsEmptyForNoAttempts() {
        assertEquals(emptyList<SubjectPerformance>(), QuizAnalytics.summarize(emptyList()))
    }
}
