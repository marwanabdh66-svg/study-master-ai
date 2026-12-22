package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class StudyProgressAnalyticsTest {
    @Test fun summarizesCompletionAndMinutes() {
        val summary = StudyProgressAnalytics.summarize(listOf(
            StudyTask("1", "رياضيات", 30, 3, null, true),
            StudyTask("2", "علوم", 45, 4, null, false),
            StudyTask("3", "إنجليزي", 15, 2, null, true)
        ))
        assertEquals(3, summary.totalTasks)
        assertEquals(2, summary.completedTasks)
        assertEquals(1, summary.pendingTasks)
        assertEquals(66, summary.completionPercentage)
        assertEquals(90, summary.plannedMinutes)
        assertEquals(45, summary.completedMinutes)
    }

    @Test fun emptyPlanHasZeroPercent() {
        assertEquals(0, StudyProgressAnalytics.summarize(emptyList()).completionPercentage)
    }
}
