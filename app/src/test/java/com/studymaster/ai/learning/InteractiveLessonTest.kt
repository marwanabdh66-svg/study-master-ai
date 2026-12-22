package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class InteractiveLessonTest {
    @Test
    fun lessonProgressIsCalculatedFromUniqueCompletedSteps() {
        val lesson = InteractiveLesson(
            id = "lesson-1",
            institutionId = "ye-univ-sanaa",
            subjectId = "physics",
            title = "مقدمة في الحركة",
            sourceReference = null,
            steps = listOf(
                LessonStep("s1", "المفهوم", "تعريف الحركة"),
                LessonStep("s2", "مثال", "مثال تطبيقي")
            )
        )
        val progress = LessonProgress("lesson-1", emptySet())
            .markCompleted(lesson, "s1")
            .markCompleted(lesson, "s1")
        assertEquals(50, progress.percentage(lesson))
    }
}
