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

    @Test fun coverageReportsMissingLinesWithoutPretendingTranslationIsComplete() {
        val coverage = BookTranslationCoveragePolicy.evaluate(
            title = "Unit One",
            body = "Good morning\\nOpen your book.\\nUnmapped sentence",
            translations = listOf(
                BookLineTranslation("Unit One", "الوحدة الأولى"),
                BookLineTranslation("Good morning", "صباح الخير")
            )
        )
        assertEquals(2, coverage.translatedLineCount)
        assertEquals(4, coverage.totalLineCount)
        assertEquals(listOf("Open your book.", "Unmapped sentence"), coverage.missingSourceLines)
        assertFalse(coverage.isComplete)
        assertEquals(0.5f, coverage.fraction, 0.0001f)
    }

    @Test fun completeCoverageRequiresEveryDistinctNonblankLine() {
        val coverage = BookTranslationCoveragePolicy.evaluate(
            title = "Lesson",
            body = "Hello\\n\\nHello",
            translations = listOf(
                BookLineTranslation("Lesson", "الدرس"),
                BookLineTranslation("Hello", "مرحباً")
            )
        )
        assertTrue(coverage.isComplete)
        assertEquals(1f, coverage.fraction, 0f)
        assertTrue(coverage.missingSourceLines.isEmpty())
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
