package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageAnswerNormalizerTest {
    @Test fun ignoresCaseAndOuterPunctuation() {
        assertTrue(LanguageAnswerNormalizer.matches("  HELLO! ", listOf("hello")))
    }

    @Test fun collapsesRepeatedWhitespace() {
        assertTrue(LanguageAnswerNormalizer.matches("good   morning", listOf("good morning")))
    }

    @Test fun ignoresArabicDiacriticsAndTatweel() {
        assertTrue(LanguageAnswerNormalizer.matches("مُـدَرِّس", listOf("مدرس")))
    }

    @Test fun rejectsBlankAnswers() {
        assertFalse(LanguageAnswerNormalizer.matches(" !!! ", listOf("hello")))
    }

    @Test fun preservesMeaningfulInternalPunctuation() {
        assertFalse(LanguageAnswerNormalizer.matches("can't", listOf("cant")))
    }
}
