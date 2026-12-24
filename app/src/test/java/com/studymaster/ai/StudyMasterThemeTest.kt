package com.studymaster.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class StudyMasterThemeTest {
    @Test
    fun eachAgeBandReceivesItsOwnPalette() {
        val child = paletteForAge("8")
        val preteen = paletteForAge("11")
        val teen = paletteForAge("15")
        val adult = paletteForAge("20")

        assertNotEquals(child, preteen)
        assertNotEquals(preteen, teen)
        assertNotEquals(teen, adult)
        assertNotEquals(child.primary, preteen.primary)
        assertNotEquals(preteen.primary, teen.primary)
    }

    @Test
    fun arabicAndPersianAgeDigitsResolveToTheSamePaletteAsWesternDigits() {
        assertEquals(paletteForAge("١١"), paletteForAge("11"))
        assertEquals(paletteForAge("۱۵"), paletteForAge("15"))
        assertEquals(paletteForAge("۸"), paletteForAge("8"))
    }

    @Test
    fun invalidAndOutOfRangeAgesUseTheGeneralPalette() {
        val general = paletteForAge("")
        assertEquals(general, paletteForAge("غير معروف"))
        assertEquals(general, paletteForAge("101"))
        assertEquals(general, paletteForAge("-2"))
    }
}
