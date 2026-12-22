package com.studymaster.ai.learning

data class VocabularyItem(
    val id: String,
    val languageCode: String,
    val term: String,
    val acceptedAnswers: List<String>,
    val exampleSentence: String = ""
) {
    fun isValid(): Boolean =
        id.isNotBlank() && languageCode.isNotBlank() && term.isNotBlank() &&
            acceptedAnswers.any { it.isNotBlank() }
}

data class VocabularyAnswer(val itemId: String, val answer: String)

data class LanguagePracticeResult(
    val total: Int,
    val correct: Int,
    val percentage: Int,
    val incorrectItemIds: List<String>
)

object LanguagePracticeEngine {
    fun grade(items: List<VocabularyItem>, answers: List<VocabularyAnswer>): LanguagePracticeResult {
        require(items.all { it.isValid() }) { "invalid vocabulary item" }
        require(items.map { it.id }.distinct().size == items.size) { "vocabulary IDs must be unique" }
        require(answers.map { it.itemId }.distinct().size == answers.size) { "duplicate answers are not allowed" }
        val itemMap = items.associateBy { it.id }
        require(answers.all { it.itemId in itemMap }) { "answer references an unknown item" }
        val incorrect = answers.filter { answer ->
            val item = itemMap.getValue(answer.itemId)
            item.acceptedAnswers.none { it.trim().equals(answer.answer.trim(), ignoreCase = true) }
        }.map { it.itemId }
        val correct = answers.size - incorrect.size
        return LanguagePracticeResult(
            total = items.size,
            correct = correct,
            percentage = if (items.isEmpty()) 0 else correct * 100 / items.size,
            incorrectItemIds = incorrect
        )
    }
}
