package com.studymaster.ai.data.catalog

import org.junit.Assert.*
import org.junit.Test

class UniversityAcademicPlanTest {
    private fun course(code: String, prerequisites: Set<String> = emptySet()) =
        PlannedUniversityCourse(
            UniversityCourseKey("sanaa", "الهندسة", "المدنية", "هندسة مدنية", "الأول", "الأول", "2026-2027", code),
            "مقرر $code", 3, prerequisites
        )

    private fun plan() = UniversityAcademicPlan(
        "sanaa", "الهندسة", "المدنية", "هندسة مدنية", "2026-2027",
        listOf(course("MATH101"), course("PHYS101", setOf("MATH101")), course("DRAW101"))
    )

    @Test fun availableCoursesRespectPrerequisites() {
        assertEquals(setOf("MATH101", "DRAW101"), plan().availableCourses(emptySet()).map { it.key.courseCode }.toSet())
        assertEquals(setOf("PHYS101", "DRAW101"), plan().availableCourses(setOf("MATH101")).map { it.key.courseCode }.toSet())
    }

    @Test fun planRejectsCourseFromAnotherInstitution() {
        val invalid = plan().copy(courses = listOf(course("MATH101").copy(
            key = course("MATH101").key.copy(institutionId = "aden")
        )))
        assertTrue("course_identity_mismatch" in invalid.validationErrors())
    }

    @Test fun planRejectsMissingPrerequisiteAndCycles() {
        val missing = plan().copy(courses = listOf(course("PHYS101", setOf("UNKNOWN"))))
        assertTrue("prerequisite_reference_invalid" in missing.validationErrors())
        val cyclic = plan().copy(courses = listOf(
            course("A", setOf("B")), course("B", setOf("A"))
        ))
        assertTrue("prerequisite_cycle" in cyclic.validationErrors())
    }

    @Test(expected = IllegalArgumentException::class)
    fun completedCourseMustBelongToSamePlan() {
        plan().availableCourses(setOf("OTHER-UNIVERSITY-COURSE"))
    }
}
