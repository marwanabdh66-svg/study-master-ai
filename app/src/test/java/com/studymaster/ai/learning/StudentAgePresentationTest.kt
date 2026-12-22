package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentAgePresentationTest {
    @Test
    fun childGetsPlayfulGuidance() {
        val result = StudentAgePresentationResolver.resolve("10")
        assertEquals("CHILD", result.modeId)
        assertTrue(result.usesPlayfulLanguage)
    }

    @Test
    fun teenagerGetsGoalOrientedGuidance() {
        assertEquals("TEEN", StudentAgePresentationResolver.resolve("16").modeId)
    }

    @Test
    fun adultGetsAcademicGuidance() {
        assertEquals("ADULT", StudentAgePresentationResolver.resolve("22").modeId)
    }

    @Test
    fun invalidAgeUsesNeutralDefaults() {
        assertEquals("GENERAL", StudentAgePresentationResolver.resolve("unknown").modeId)
    }
}
