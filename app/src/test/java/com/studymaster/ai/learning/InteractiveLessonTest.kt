package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    @Test
    fun lessonRejectsUnsafeSourceAndOversizedOrDuplicateSteps() {
        val base = InteractiveLesson(
            id = "lesson-safe",
            institutionId = "school-sanaa",
            subjectId = "science",
            title = "درس العلوم",
            sourceReference = "https://example.org/lesson",
            steps = listOf(LessonStep("one", "الخطوة", "المحتوى"))
        )
        assertEquals(true, base.isValid())
        assertFalse(base.copy(sourceReference = "http://example.org/lesson").isValid())
        assertFalse(base.copy(sourceReference = "https://user:pass@example.org/lesson").isValid())
        assertFalse(base.copy(steps = listOf(
            LessonStep("same", "الأولى", "محتوى"),
            LessonStep("same", "الثانية", "محتوى")
        )).isValid())
        assertFalse(base.copy(steps = List(101) {
            LessonStep("step-$it", "عنوان", "محتوى")
        }).isValid())
    }

}
