package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookTranslationEngineTest {
    @Test fun translatesOnlyExplicitlyMappedLinesAndPreservesLayout() {
        val translations = listOf(
            BookLineTranslation("Good morning", "صباح الخير"),
            BookLineTranslation("Open your book.", "افتح كتابك.")
        )
        assertEquals(
            "صباح الخير\nUntranslated line\nافتح كتابك.",
            BookTranslationEngine.translateLines(
                "Good morning\nUntranslated line\nOpen your book.",
                translations
            )
        )
    }

    @Test fun translationRequiresBothSourceAndTargetText() {
        assertFalse(BookLineTranslation("Hello", " ").isValid())
        assertFalse(BookLineTranslation("", "مرحباً").isValid())
        assertTrue(BookLineTranslation("Hello", "مرحباً").isValid())
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateSourceLinesAreRejected() {
        BookTranslationEngine.translateLines(
            "Hello",
            listOf(
                BookLineTranslation("Hello", "مرحباً"),
                BookLineTranslation("Hello", "أهلاً")
            )
        )
    }
}
