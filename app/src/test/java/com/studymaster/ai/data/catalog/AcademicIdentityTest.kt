package com.studymaster.ai.data.catalog

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademicIdentityTest {
    @Test
    fun schoolCurriculumRequiresSpecificSystemAndEdition() {
        val incomplete = SchoolCurriculumKey(
            SchoolSystem.OTHER, "صنعاء", "التاسع الأساسي", "العلوم", "", "2026/2027"
        )
        assertFalse(incomplete.isValid())
        val complete = incomplete.copy(schoolSystem = SchoolSystem.SANAA, edition = "2026")
        assertTrue(complete.isValid())
    }

    @Test
    fun universityCourseRequiresInstitutionAndFullPlanPath() {
        val key = UniversityCourseKey(
            institutionId = "ye-univ-sanaa",
            college = "كلية العلوم",
            department = "الرياضيات",
            program = "رياضيات",
            level = "المستوى الأول",
            semester = "الفصل الأول",
            academicYear = "2026/2027",
            courseCode = "MATH101"
        )
        assertTrue(key.isValid())
        assertFalse(key.copy(institutionId = "").isValid())
    }
}
