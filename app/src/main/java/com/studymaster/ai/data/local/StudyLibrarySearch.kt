package com.studymaster.ai.data.local

import java.text.Normalizer
import java.util.Locale

/**
 * Small, deterministic Arabic/Latin search normalizer for the locally scoped
 * study library. It never changes stored course names or identifiers.
 */
object StudyLibrarySearch {
    fun normalize(value: String): String {
        val decomposed = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
        return buildString(decomposed.length) {
            decomposed.forEach { char ->
                val type = Character.getType(char)
                if (type != Character.NON_SPACING_MARK.toInt() &&
                    type != Character.COMBINING_SPACING_MARK.toInt() &&
                    type != Character.ENCLOSING_MARK.toInt() &&
                    char != '\u0640'
                ) append(char)
            }
        }.lowercase(Locale.ROOT)
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace(Regex("\\s+"), " ")
    }

    fun matches(record: StudyRecord, query: String): Boolean {
        val needle = normalize(query)
        if (needle.isBlank()) return true
        return normalize(record.courseName).contains(needle) ||
            normalize(record.courseCode).contains(needle)
    }
}
