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
    fun everyAgeBoundaryResolvesToExpectedMode() {
        val expected = mapOf(
            "3" to "GENERAL",
            "4" to "CHILD",
            "9" to "CHILD",
            "10" to "PRETEEN",
            "12" to "PRETEEN",
            "13" to "TEEN",
            "17" to "TEEN",
            "18" to "ADULT",
            "100" to "ADULT",
            "101" to "GENERAL"
        )
        expected.forEach { (age, mode) ->
            assertEquals("Unexpected mode for age $age", mode, StudentAgeUiProfileResolver.resolve(age).modeId)
        }
    }

    @Test
    fun invalidAndNonNumericAgesUseSafeGeneralLayout() {
        listOf("", "unknown", "-1", "3.5").forEach { value ->
            val profile = StudentAgeUiProfileResolver.resolve(value)
            assertEquals("GENERAL", profile.modeId)
            assertEquals(48f, profile.minimumControlHeightDp)
            assertEquals(1f, profile.bodyTextScale)
            assertEquals(1f, profile.headingTextScale)
        }
    }

    @Test
    fun arabicAndPersianNumeralsNormalizeForRegistration() {
        assertEquals("18", normalizeStudentAgeInput("١٨"))
        assertEquals("27", normalizeStudentAgeInput("۲۷"))
        assertEquals("105", normalizeStudentAgeInput("١٠٥"))
        assertEquals("18", normalizeStudentAgeInput(" ١٨ سنة "))
        assertEquals("", normalizeStudentAgeInput("3.5"))
        assertEquals("", normalizeStudentAgeInput("٣٫٥"))
        assertEquals("", normalizeStudentAgeInput("-18"))
        assertEquals("ADULT", StudentAgeUiProfileResolver.resolve("١٨").modeId)
        assertEquals("CHILD", StudentAgeUiProfileResolver.resolve("٧").modeId)
    }


    @Test
    fun agePaletteUsesArabicAndPersianNumeralsLikeWesternDigits() {
        assertEquals(paletteForAge("7").primary, paletteForAge("٧").primary)
        assertEquals(paletteForAge("11").primary, paletteForAge("۱۱").primary)
        assertEquals(paletteForAge("16").primary, paletteForAge("١٦").primary)
    }

    @Test
    fun childControlsAreNeverSmallerThanOlderAgeControls() {
        val child = StudentAgeUiProfileResolver.resolve("7")
        val preteen = StudentAgeUiProfileResolver.resolve("11")
        val teen = StudentAgeUiProfileResolver.resolve("15")
        val adult = StudentAgeUiProfileResolver.resolve("25")
        assertTrue(child.minimumControlHeightDp >= preteen.minimumControlHeightDp)
        assertTrue(preteen.minimumControlHeightDp >= teen.minimumControlHeightDp)
        assertTrue(teen.minimumControlHeightDp >= adult.minimumControlHeightDp)
        assertTrue(child.pagePaddingDp >= adult.pagePaddingDp)
        assertTrue(child.sectionSpacingDp >= adult.sectionSpacingDp)
    }
}
