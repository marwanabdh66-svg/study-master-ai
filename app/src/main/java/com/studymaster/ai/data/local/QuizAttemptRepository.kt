package com.studymaster.ai.data.local

import com.studymaster.ai.learning.QuizResult
import kotlinx.coroutines.flow.Flow

class QuizAttemptRepository(private val dao: QuizAttemptDao) {
    suspend fun save(attemptId: String, subjectId: String, result: QuizResult, submittedAtEpochMillis: Long) {
        require(attemptId.isNotBlank() && subjectId.isNotBlank())
        require(submittedAtEpochMillis >= 0)
        require(result.institutionId.isNotBlank())
        require(result.totalQuestions >= 0 && result.answeredQuestions in 0..result.totalQuestions)
        require(result.correctAnswers in 0..result.answeredQuestions)
        require(result.incorrectAnswers == result.answeredQuestions - result.correctAnswers)
        require(result.unansweredQuestions == result.totalQuestions - result.answeredQuestions)
        require(result.percentage in 0..100)
        dao.insert(QuizAttemptEntity(
            attemptId, result.institutionId, subjectId, result.totalQuestions,
            result.answeredQuestions, result.correctAnswers, result.incorrectAnswers,
            result.unansweredQuestions, result.percentage, submittedAtEpochMillis
        ))
    }

    fun observeSubject(institutionId: String, subjectId: String): Flow<List<QuizAttemptEntity>> {
        require(institutionId.isNotBlank() && subjectId.isNotBlank())
        return dao.observeSubjectAttempts(institutionId.trim(), subjectId.trim())
    }

    fun observeCount(institutionId: String): Flow<Int> {
        require(institutionId.isNotBlank())
        return dao.observeAttemptCount(institutionId.trim())
    }
}
