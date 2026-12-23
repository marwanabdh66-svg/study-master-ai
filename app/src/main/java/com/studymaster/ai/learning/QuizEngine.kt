package com.studymaster.ai.learning

data class QuizQuestionScope(
    val institutionId: String,
    val subjectId: String,
    val schoolSystem: String?,
    val gradeOrLevel: String,
    val college: String?,
    val department: String?,
    val program: String?,
    val semester: String,
    val academicYear: String
) {
    fun isValid(): Boolean = institutionId.isNotBlank() && subjectId.isNotBlank() && gradeOrLevel.isNotBlank() &&
        semester.isNotBlank() && academicYear.isNotBlank()
}

data class QuizQuestion(
    val id: String,
    val institutionId: String,
    val subjectId: String,
    val prompt: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String = "",
    val difficulty: Int = 1,
    val academicScope: QuizQuestionScope? = null
) {
    fun isValid(): Boolean =
        id.isNotBlank() && institutionId.isNotBlank() && subjectId.isNotBlank() &&
            prompt.isNotBlank() && options.size >= 2 &&
            correctOptionIndex in options.indices && difficulty in 1..5 &&
            (academicScope == null || (academicScope.isValid() && academicScope.institutionId == institutionId))
}

data class QuizAnswer(val questionId: String, val selectedOptionIndex: Int)

data class QuestionFeedback(
    val questionId: String,
    val selectedOptionIndex: Int?,
    val correctOptionIndex: Int,
    val isCorrect: Boolean,
    val explanation: String
)

data class QuizResult(
    val institutionId: String,
    val totalQuestions: Int,
    val answeredQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val unansweredQuestions: Int,
    val percentage: Int,
    val feedback: List<QuestionFeedback>
)

object QuizScoring {
    fun evaluate(
        institutionId: String,
        questions: List<QuizQuestion>,
        answers: List<QuizAnswer>
    ): QuizResult {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        require(questions.all { it.isValid() }) { "quiz contains invalid questions" }
        require(questions.all { it.institutionId == institutionId }) {
            "quiz cannot mix questions from different institutions"
        }
        require(questions.map { it.id }.distinct().size == questions.size) {
            "question IDs must be unique"
        }
        require(answers.map { it.questionId }.distinct().size == answers.size) {
            "an answer can be submitted only once per question"
        }
        val byQuestion = questions.associateBy { it.id }
        require(answers.all { answer ->
            val question = byQuestion[answer.questionId]
            question != null && answer.selectedOptionIndex in question.options.indices
        }) { "answer references an unknown question or option" }

        val answerMap = answers.associate { it.questionId to it.selectedOptionIndex }
        val feedback = questions.map { question ->
            val selected = answerMap[question.id]
            QuestionFeedback(
                questionId = question.id,
                selectedOptionIndex = selected,
                correctOptionIndex = question.correctOptionIndex,
                isCorrect = selected == question.correctOptionIndex,
                explanation = question.explanation
            )
        }
        val correct = feedback.count { it.isCorrect }
        val answered = answers.size
        val total = questions.size
        return QuizResult(
            institutionId = institutionId,
            totalQuestions = total,
            answeredQuestions = answered,
            correctAnswers = correct,
            incorrectAnswers = answered - correct,
            unansweredQuestions = total - answered,
            percentage = if (total == 0) 0 else (correct * 100) / total,
            feedback = feedback
        )
    }
}
