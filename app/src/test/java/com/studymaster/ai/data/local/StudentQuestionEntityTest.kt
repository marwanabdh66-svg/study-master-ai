package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentQuestionEntityTest {
    private fun valid() = StudentQuestionEntity(
        questionId = "q-1",
        studentScopeId = "student-scope-a",
        institutionId = "institution-a",
        subjectId = "math-basics",
        gradeOrLevel = "الصف الأول الثانوي",
        semester = "غير محدد",
        academicYear = "غير محدد",
        schoolSystem = "صنعاء",
        college = "",
        department = "",
        program = "",
        prompt = "ما ناتج 2 + 2؟",
        optionA = "3",
        optionB = "4",
        optionC = "5",
        optionD = "6",
        correctOptionIndex = 1,
        explanation = "نجمع العددين.",
        difficulty = 1,
        sourceReference = null,
        updatedAtEpochMillis = 10L
    )

    @Test fun acceptsWellFormedStudentAuthoredQuestion() {
        assertTrue(valid().isValid())
    }

    @Test fun rejectsUnverifiedOfficialClaimAndInvalidOptionIndex() {
        assertFalse(valid().copy(verificationState = "OFFICIALLY_VERIFIED").isValid())
        assertFalse(valid().copy(correctOptionIndex = 4).isValid())
    }

    @Test fun rejectsMissingStudentScopeAndEmptyOptions() {
        assertFalse(valid().copy(studentScopeId = "").isValid())
        assertFalse(valid().copy(optionC = " ").isValid())
    }
}
