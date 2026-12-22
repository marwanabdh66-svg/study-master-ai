package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class StudyRecordTest {
    @Test
    fun universityRecordKeepsItsInstitutionAndCurriculumIdentity() {
        val sanaa = StudyRecord(
            institutionId = "ye-sanaa-university",
            institutionName = "جامعة صنعاء",
            educationTrack = "UNIVERSITY",
            collegeName = "كلية الطب",
            departmentName = "الطب البشري",
            programName = "الطب والجراحة",
            levelName = "المستوى الأول",
            semesterName = "الفصل الأول",
            academicYear = "2026-2027",
            courseCode = "MED-101",
            courseName = "مقرر تجريبي",
            updatedAtEpochMillis = 1L
        )
        assertEquals("ye-sanaa-university", sanaa.institutionId)
        assertEquals("جامعة صنعاء", sanaa.institutionName)
        assertNotEquals("ye-aden-university", sanaa.institutionId)
    }
}
