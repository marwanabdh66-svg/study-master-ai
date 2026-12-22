package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentExperiencePolicyTest {
    @Test
    fun middleSchoolProfileOnlyAllowsSchoolResources() {
        val profile = StudentStudyProfile(
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            grade = "الثاني الإعدادي"
        )

        val policy = StudentExperiencePolicy.resolve(profile)

        assertTrue(policy.isConfigured)
        assertTrue(policy.allows(StudentEducationKind.SCHOOL))
        assertFalse(policy.allows(StudentEducationKind.UNIVERSITY))
        assertFalse(policy.allows(StudentEducationKind.INSTITUTE))
        assertFalse(policy.showUniversityFields)
    }

    @Test
    fun universityProfileOnlyAllowsUniversityResources() {
        val profile = StudentStudyProfile(
            educationTrack = "جامعي",
            institutionId = "ye-univ-sanaa",
            college = "الطب",
            program = "طب عام",
            level = "الأول"
        )

        val policy = StudentExperiencePolicy.resolve(profile)

        assertTrue(policy.isConfigured)
        assertTrue(policy.allows(StudentEducationKind.UNIVERSITY))
        assertFalse(policy.allows(StudentEducationKind.SCHOOL))
        assertFalse(policy.allows(StudentEducationKind.INSTITUTE))
        assertTrue(policy.showUniversityFields)
    }

    @Test
    fun incompleteOrUnknownProfileIsNotConfigured() {
        val incompleteSchool = StudentExperiencePolicy.resolve(
            StudentStudyProfile(educationTrack = "مدرسي", grade = "الثالث الإعدادي")
        )
        val unknown = StudentExperiencePolicy.resolve(StudentStudyProfile())

        assertFalse(incompleteSchool.isConfigured)
        assertFalse(incompleteSchool.allows(StudentEducationKind.UNIVERSITY))
        assertFalse(unknown.isConfigured)
        assertFalse(unknown.allows(StudentEducationKind.SCHOOL))
    }
}
