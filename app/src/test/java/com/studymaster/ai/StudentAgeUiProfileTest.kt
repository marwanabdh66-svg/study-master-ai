package com.studymaster.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentAgeUiProfileTest {
    @Test
    fun childReceivesLargerTextAndTouchTargets() {
        val profile = StudentAgeUiProfileResolver.resolve("8")
        assertEquals("CHILD", profile.modeId)
        assertTrue(profile.bodyTextScale > 1f)
        assertTrue(profile.headingTextScale > 1f)
        assertTrue(profile.minimumControlHeightDp >= 52f)
    }

    @Test
    fun preteenReceivesIntermediateSizing() {
        val profile = StudentAgeUiProfileResolver.resolve("11")
        assertEquals("PRETEEN", profile.modeId)
        assertTrue(profile.bodyTextScale > 1f)
        assertTrue(profile.minimumControlHeightDp > 48f)
    }

    @Test
    fun teenAndAdultKeepCompactReadableSizing() {
        val teen = StudentAgeUiProfileResolver.resolve("16")
        val adult = StudentAgeUiProfileResolver.resolve("22")
        assertEquals("TEEN", teen.modeId)
        assertEquals("ADULT", adult.modeId)
        assertTrue(teen.minimumControlHeightDp >= 48f)
        assertTrue(adult.minimumControlHeightDp >= 48f)
    }

    @Test
    fun invalidAgeUsesSafeGeneralLayout() {
        val profile = StudentAgeUiProfileResolver.resolve("unknown")
        assertEquals("GENERAL", profile.modeId)
        assertEquals(48f, profile.minimumControlHeightDp)
        assertEquals(1f, profile.bodyTextScale)
    }
}
