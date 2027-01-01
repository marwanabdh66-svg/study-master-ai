package com.studymaster.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SchoolEducationPolicyTest {
    @Test
    fun exposesOnlyAvailableSchoolStages() {
        assertEquals(
            listOf("basic", "secondary"),
            SchoolEducationPolicy.visibleStages(listOf("university", "basic", "secondary", "university"))
        )
    }

    @Test
    fun rejectsUniversityProfilesFromTheSchoolApp() {
        assertTrue(SchoolEducationPolicy.isSchoolStage("basic"))
        assertTrue(SchoolEducationPolicy.isSchoolStage("secondary"))
        assertFalse(SchoolEducationPolicy.isSchoolStage("university"))
        assertFalse(SchoolEducationPolicy.isSchoolStage("master"))
    }
}
