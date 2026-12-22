package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class LanguagePracticeEngineTest {
    @Test
    fun gradesAcceptedAnswersWithoutCaseSensitivity() {
        val items = listOf(
            VocabularyItem("v1", "en", "كتاب", listOf("book")),
            VocabularyItem("v2", "en", "ماء", listOf("water", "H2O"))
        )
        val result = LanguagePracticeEngine.grade(
            items,
            listOf(VocabularyAnswer("v1", "BOOK"), VocabularyAnswer("v2", "water"))
        )
        assertEquals(2, result.correct)
        assertEquals(100, result.percentage)
    }
}
