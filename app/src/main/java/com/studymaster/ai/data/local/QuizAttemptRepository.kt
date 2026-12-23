package com.studymaster.ai.data.local

import com.studymaster.ai.learning.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class QuizAttemptRepository(private val dao: QuizAttemptDao) {
    suspend fun save(
        attemptId: String,
        subjectId: String,
        policy: StudentExperiencePolicy,
        result: QuizResult,
        submittedAtEpochMillis: Long
    ) {
        require(attemptId.isNotBlank() && subjectId.isNotBlank())
        require(policy.isConfigured && policy.kind != StudentEducationKind.UNSET)
        val studentScopeId = policy.studentScopeId
        val institutionId = policy.contentScope.institutionId
        require(policy.ownsInstitutionScope(studentScopeId, institutionId))
        require(submittedAtEpochMillis >= 0)
        require(result.totalQuestions >= 0 && result.answeredQuestions in 0..result.totalQuestions)
        require(result.correctAnswers in 0..result.answeredQuestions)
        require(result.incorrectAnswers == result.answeredQuestions - result.correctAnswers)
        require(result.unansweredQuestions == result.totalQuestions - result.answeredQuestions)
        require(result.percentage in 0..100)
        dao.insert(QuizAttemptEntity(
            attemptId, institutionId, subjectId, result.totalQuestions,
            result.answeredQuestions, result.correctAnswers, result.incorrectAnswers,
            result.unansweredQuestions, result.percentage, submittedAtEpochMillis, studentScopeId
        ))
    }

    fun observeSubject(policy: StudentExperiencePolicy, subjectId: String): Flow<List<QuizAttemptEntity>> {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            subjectId.isBlank()
        ) return emptyFlow()
        return dao.observeSubjectAttempts(policy.studentScopeId, subjectId.trim())
    }

    fun observeCount(policy: StudentExperiencePolicy): Flow<Int> =
        if (!policy.ownsStudentScope(policy.studentScopeId)) kotlinx.coroutines.flow.flowOf(0)
        else dao.observeAttemptCount(policy.studentScopeId)
}
