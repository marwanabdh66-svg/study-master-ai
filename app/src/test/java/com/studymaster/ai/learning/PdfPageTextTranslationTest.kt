package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfPageTextTranslationTest {
    @Test fun acceptsOnlyBoundedNormalizedTextRegions() {
        assertTrue(PdfPageTextTranslation("Hello", "مرحباً", 0.1f, 0.2f, 0.5f, 0.1f).isValid())
        assertFalse(PdfPageTextTranslation("Hello", "مرحباً", -0.1f, 0.2f, 0.5f, 0.1f).isValid())
        assertFalse(PdfPageTextTranslation("Hello", "مرحباً", 0.8f, 0.2f, 0.5f, 0.1f).isValid())
        assertFalse(PdfPageTextTranslation(" ", "مرحباً", 0.1f, 0.2f, 0.5f, 0.1f).isValid())
    }
}
