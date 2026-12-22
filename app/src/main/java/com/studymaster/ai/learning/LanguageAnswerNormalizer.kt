package com.studymaster.ai.learning

import java.text.Normalizer
import java.util.Locale

/**
 * Normalizes learner text for tolerant language-practice grading.
 * It does not translate text or claim semantic equivalence.
 */
object LanguageAnswerNormalizer {
    fun normalize(value: String): String {
        val decomposed = Normalizer.normalize(value.trim(), Normalizer.Form.NFKC)
        return decomposed
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), " ")
            .replace(Regex("^[\\p{Punct}\\p{IsPunctuation}]+|[\\p{Punct}\\p{IsPunctuation}]+$"), "")
            .trim()
    }

    fun matches(answer: String, acceptedAnswers: List<String>): Boolean {
        val normalized = normalize(answer)
        return normalized.isNotEmpty() &&
            acceptedAnswers.any { normalize(it) == normalized }
    }
}
