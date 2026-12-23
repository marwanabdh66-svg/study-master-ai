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
            .replace("ـ", "")
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace(Regex("\\s+"), " ")
            .replace(Regex("^[\\p{P}]+|[\\p{P}]+$"), "")
            .trim()
    }

    fun matches(answer: String, acceptedAnswers: List<String>): Boolean {
        val normalized = normalize(answer)
        return normalized.isNotEmpty() &&
            acceptedAnswers.any { normalize(it) == normalized }
    }
}
