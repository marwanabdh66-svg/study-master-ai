package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyLibrarySearchTest {
    private fun record(name: String, code: String = "AR101") = StudyRecord(
        institutionId = "school-1",
        institutionName = "مدرسة",
        educationTrack = "مدرسي",
        levelName = "الثامن",
        semesterName = "",
        academicYear = "2026",
        courseCode = code,
        courseName = name,
        programName = "صنعاء",
        updatedAtEpochMillis = 1L
    )

    @Test
    fun arabicSearchIgnoresDiacriticsTatweelAndAlefVariants() {
        assertTrue(StudyLibrarySearch.matches(record("اللُّغَة العَرَبِيَّة"), "اللغة العربية"))
        assertTrue(StudyLibrarySearch.matches(record("آداب"), "اداب"))
        assertTrue(StudyLibrarySearch.matches(record("مـادة الرياضيات"), "مادة الرياضيات"))
    }

    @Test
    fun searchMatchesCourseCodeAndLatinCaseInsensitively() {
        assertTrue(StudyLibrarySearch.matches(record("العلوم", "Bio-101"), "bio-101"))
        assertTrue(StudyLibrarySearch.matches(record("العلوم"), "العلوم"))
    }

    @Test
    fun blankSearchMatchesAndUnrelatedSearchDoesNot() {
        assertTrue(StudyLibrarySearch.matches(record("الكيمياء"), "   "))
        assertFalse(StudyLibrarySearch.matches(record("الكيمياء"), "التاريخ"))
    }
}
