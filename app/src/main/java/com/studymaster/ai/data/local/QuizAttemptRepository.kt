package com.studymaster.ai.data.local

import androidx.room.withTransaction
import com.studymaster.ai.learning.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.UUID

class QuizAttemptRepository(
    private val dao: QuizAttemptDao,
    private val database: StudyMasterDatabase? = null
) {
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
        inDatabaseTransaction {
            dao.insert(
                QuizAttemptEntity(
                    attemptId, institutionId, subjectId, result.totalQuestions,
                    result.answeredQuestions, result.correctAnswers, result.incorrectAnswers,
                    result.unansweredQuestions, result.percentage, submittedAtEpochMillis, studentScopeId
                )
            )
            database?.studentSyncDao()?.appendLocalChange(
                StudentSyncChangeEntity(
                    changeId = UUID.randomUUID().toString(),
                    studentScopeId = studentScopeId,
                    revision = 1L,
                    entityType = "quiz_attempt",
                    entityId = attemptId,
                    operation = "UPSERT",
                    payloadDigest = null,
                    createdAtEpochMillis = submittedAtEpochMillis.coerceAtLeast(1L)
                )
            )
        }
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

    private suspend fun <T> inDatabaseTransaction(block: suspend () -> T): T {
        val db = database ?: return block()
        return db.withTransaction { block() }
    }
}
