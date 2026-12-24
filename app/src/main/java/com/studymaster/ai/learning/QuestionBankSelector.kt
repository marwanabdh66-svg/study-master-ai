package com.studymaster.ai.learning

/**
 * Selects only questions belonging to the requested institution and subject.
 * Questions from another institution are never used as a fallback.
 */
object QuestionBankSelector {
    /**
     * Strictly selects a single curriculum slice. Unscoped questions are deliberately
     * excluded; callers must not fall back to another year, grade, system or program.
     */
    fun selectScoped(
        scope: QuizQuestionScope,
        questions: List<QuizQuestion>,
        limit: Int,
        difficulty: Int? = null
    ): List<QuizQuestion> {
        require(scope.isValid()) { "academic scope is invalid" }
        require(limit > 0) { "limit must be positive" }
        require(difficulty == null || difficulty in 1..5) { "difficulty must be between 1 and 5" }
        require(questions.all { it.isValid() }) { "question bank contains invalid questions" }
        require(questions.map { it.id }.distinct().size == questions.size) {
            "question IDs must be unique"
        }
        return questions.asSequence()
            .filter { it.academicScope == scope }
            .filter { it.institutionId == scope.institutionId && it.subjectId == scope.subjectId }
            .filter { difficulty == null || it.difficulty == difficulty }
            .take(limit)
            .toList()
    }

    fun select(
        institutionId: String,
        subjectId: String,
        questions: List<QuizQuestion>,
        limit: Int,
        difficulty: Int? = null
    ): List<QuizQuestion> {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        require(subjectId.isNotBlank()) { "subjectId is required" }
        require(limit > 0) { "limit must be positive" }
        require(difficulty == null || difficulty in 1..5) { "difficulty must be between 1 and 5" }
        require(questions.all { it.isValid() }) { "question bank contains invalid questions" }
        require(questions.map { it.id }.distinct().size == questions.size) {
            "question IDs must be unique"
        }

        return questions.asSequence()
            .filter { it.institutionId == institutionId && it.subjectId == subjectId }
            .filter { difficulty == null || it.difficulty == difficulty }
            .take(limit)
            .toList()
    }
}
