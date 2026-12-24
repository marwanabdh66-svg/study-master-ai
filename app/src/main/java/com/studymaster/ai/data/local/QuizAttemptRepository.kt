package com.studymaster.ai.data.local

import androidx.room.withTransaction
import com.studymaster.ai.learning.QuizResult
import com.studymaster.ai.learning.QuizQuestion
import com.studymaster.ai.learning.QuizAnswer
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
        questions: List<QuizQuestion>,
        answers: List<QuizAnswer>,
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
        require(questions.size == result.totalQuestions && questions.isNotEmpty())
        require(questions.all { it.isValid() && it.institutionId == institutionId && it.subjectId == subjectId })
        require(questions.map { it.id }.distinct().size == questions.size)
        require(answers.map { it.questionId }.distinct().size == answers.size)
        val questionById = questions.associateBy { it.id }
        require(answers.all { answer ->
            val question = questionById[answer.questionId]
            question != null && answer.selectedOptionIndex in question.options.indices
        })
        val answerById = answers.associate { it.questionId to it.selectedOptionIndex }
        val feedbackById = result.feedback.associateBy { it.questionId }
        require(feedbackById.keys == questionById.keys)
        require(questions.all { question ->
            val feedback = feedbackById.getValue(question.id)
            feedback.correctOptionIndex == question.correctOptionIndex &&
                feedback.selectedOptionIndex == answerById[question.id] &&
                feedback.isCorrect == (answerById[question.id] == question.correctOptionIndex)
        })
        val snapshots = questions.map { question ->
            require(question.options.size == 4) { "saved quiz snapshots require four answer options" }
            val feedback = feedbackById.getValue(question.id)
            QuizAttemptQuestionEntity(
                attemptId = attemptId,
                studentScopeId = studentScopeId,
                questionId = question.id,
                subjectId = subjectId,
                prompt = question.prompt,
                optionA = question.options[0],
                optionB = question.options[1],
                optionC = question.options[2],
                optionD = question.options[3],
                selectedOptionIndex = feedback.selectedOptionIndex,
                correctOptionIndex = feedback.correctOptionIndex,
                explanation = feedback.explanation,
                isCorrect = feedback.isCorrect
            )
        }
        inDatabaseTransaction {
            dao.insert(
                QuizAttemptEntity(
                    attemptId, institutionId, subjectId, result.totalQuestions,
                    result.answeredQuestions, result.correctAnswers, result.incorrectAnswers,
                    result.unansweredQuestions, result.percentage, submittedAtEpochMillis, studentScopeId
                )
            )
            dao.insertQuestionSnapshots(snapshots)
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

    fun observeAttemptQuestions(
        policy: StudentExperiencePolicy,
        attemptId: String
    ): Flow<List<QuizAttemptQuestionEntity>> {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            attemptId.isBlank()
        ) return emptyFlow()
        return dao.observeAttemptQuestions(policy.studentScopeId, attemptId.trim())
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
