package com.studymaster.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class StudentRegistrationFlowPolicyTest {
    @Test
    fun schoolFlowIncludesGovernorateSystemSchoolAndGrade() {
        assertEquals(
            listOf("companion", "name", "age", "track", "region", "system", "school", "grade", "review"),
            StudentRegistrationFlowPolicy.questionKeys("مدرسي")
        )
    }

    @Test
    fun universityFlowIncludesAcademicIdentityQuestions() {
        assertEquals(
            listOf("companion", "name", "age", "track", "universitySearch", "institution", "college", "department", "program", "level", "semester", "year", "review"),
            StudentRegistrationFlowPolicy.questionKeys("جامعي")
        )
    }

    @Test
    fun instituteFlowDoesNotShowSchoolOrUniversityOnlyQuestions() {
        assertEquals(
            listOf("companion", "name", "age", "track", "instituteSearch", "institution", "program", "level", "semester", "year", "review"),
            StudentRegistrationFlowPolicy.questionKeys("معهد")
        )
    }

    @Test
    fun previousAndNextNavigationStayWithinBounds() {
        assertEquals(0, StudentRegistrationFlowPolicy.previousIndex(0, 5))
        assertEquals(2, StudentRegistrationFlowPolicy.previousIndex(3, 5))
        assertEquals(4, StudentRegistrationFlowPolicy.nextIndex(4, 5))
        assertEquals(1, StudentRegistrationFlowPolicy.nextIndex(0, 5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun navigationRejectsEmptyQuestionList() {
        StudentRegistrationFlowPolicy.nextIndex(0, 0)
    }
}
