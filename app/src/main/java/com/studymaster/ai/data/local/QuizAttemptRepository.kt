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
        val snapshots = questions.mapIndexed { questionOrder, question ->
            require(question.options.size == 4) { "saved quiz snapshots require four answer options" }
            val feedback = feedbackById.getValue(question.id)
            QuizAttemptQuestionEntity(
                attemptId = attemptId,
                studentScopeId = studentScopeId,
                questionId = question.id,
                questionOrder = questionOrder,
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
            val existing = dao.findAttempt(attemptId, studentScopeId, institutionId)
            if (existing != null) {
                require(
                    existing.institutionId == institutionId &&
                        existing.subjectId == subjectId &&
                        existing.totalQuestions == result.totalQuestions &&
                        existing.answeredQuestions == result.answeredQuestions &&
                        existing.correctAnswers == result.correctAnswers &&
                        existing.incorrectAnswers == result.incorrectAnswers &&
                        existing.unansweredQuestions == result.unansweredQuestions &&
                        existing.percentage == result.percentage
                ) { "attempt ID already submitted with a different result" }
                val existingSnapshots = dao.findAttemptQuestions(attemptId, studentScopeId, institutionId)
                require(
                    existingSnapshots.size == snapshots.size &&
                        existingSnapshots.associateBy { it.questionId } ==
                        snapshots.associateBy { it.questionId }
                ) { "attempt ID already submitted with different question or answer details" }
                return@inDatabaseTransaction
            }
            dao.insert(
                QuizAttemptEntity(
                    attemptId, institutionId, subjectId, result.totalQuestions,
                    result.answeredQuestions, result.correctAnswers, result.incorrectAnswers,
                    result.unansweredQuestions, result.percentage, submittedAtEpochMillis, studentScopeId
                )
            )
            dao.insertQuestionSnapshots(snapshots)
            dao.deleteDraft(studentScopeId, institutionId, attemptId)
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

    suspend fun beginDraft(
        attemptId: String,
        subjectId: String,
        policy: StudentExperiencePolicy,
        questions: List<QuizQuestion>,
        totalSeconds: Int,
        startedAtEpochMillis: Long
    ) {
        require(attemptId.isNotBlank() && subjectId.isNotBlank())
        require(policy.isConfigured && policy.kind != StudentEducationKind.UNSET)
        require(policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        require(totalSeconds in 1..86400 && startedAtEpochMillis > 0)
        require(questions.isNotEmpty() && questions.map { it.id }.distinct().size == questions.size)
        require(questions.all {
            it.isValid() && it.institutionId == policy.contentScope.institutionId &&
                it.subjectId == subjectId && it.options.size == 4
        })
        val now = startedAtEpochMillis
        val snapshots = questions.mapIndexed { index, question ->
            QuizDraftQuestionEntity(
                attemptId = attemptId,
                studentScopeId = policy.studentScopeId,
                institutionId = policy.contentScope.institutionId,
                subjectId = subjectId,
                questionId = question.id,
                questionOrder = index,
                prompt = question.prompt,
                optionA = question.options[0],
                optionB = question.options[1],
                optionC = question.options[2],
                optionD = question.options[3],
                correctOptionIndex = question.correctOptionIndex,
                explanation = question.explanation,
                selectedOptionIndex = null,
                totalSeconds = totalSeconds,
                remainingSeconds = totalSeconds,
                startedAtEpochMillis = startedAtEpochMillis,
                updatedAtEpochMillis = now
            )
        }
        inDatabaseTransaction { dao.upsertDraftQuestions(snapshots) }
    }

    suspend fun saveDraftAnswer(
        policy: StudentExperiencePolicy,
        attemptId: String,
        questionId: String,
        selectedOptionIndex: Int,
        updatedAtEpochMillis: Long
    ): Boolean {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            attemptId.isBlank() || questionId.isBlank() || selectedOptionIndex !in 0..3 ||
            updatedAtEpochMillis <= 0
        ) return false
        return dao.updateDraftAnswer(
            policy.studentScopeId, policy.contentScope.institutionId, attemptId, questionId, selectedOptionIndex, updatedAtEpochMillis
        ) == 1
    }

    suspend fun saveDraftRemainingTime(
        policy: StudentExperiencePolicy,
        attemptId: String,
        remainingSeconds: Int,
        updatedAtEpochMillis: Long
    ): Boolean {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            attemptId.isBlank() || remainingSeconds !in 0..86400 || updatedAtEpochMillis <= 0
        ) return false
        return dao.updateDraftRemainingTime(
            policy.studentScopeId, policy.contentScope.institutionId, attemptId, remainingSeconds, updatedAtEpochMillis
        ) > 0
    }

    suspend fun findLatestDraftId(policy: StudentExperiencePolicy, subjectId: String): String? {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            subjectId.isBlank()
        ) return null
        return dao.findLatestDraftId(policy.studentScopeId, policy.contentScope.institutionId, subjectId.trim())
    }

    fun observeDraftQuestions(
        policy: StudentExperiencePolicy,
        attemptId: String
    ): Flow<List<QuizDraftQuestionEntity>> {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            attemptId.isBlank()
        ) return emptyFlow()
        return dao.observeDraftQuestions(policy.studentScopeId, policy.contentScope.institutionId, attemptId.trim())
    }

    suspend fun discardDraft(policy: StudentExperiencePolicy, attemptId: String): Boolean {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            attemptId.isBlank()
        ) return false
        return dao.deleteDraft(policy.studentScopeId, policy.contentScope.institutionId, attemptId.trim()) > 0
    }

    fun observeAttemptQuestions(
        policy: StudentExperiencePolicy,
        attemptId: String
    ): Flow<List<QuizAttemptQuestionEntity>> {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            attemptId.isBlank()
        ) return emptyFlow()
        return dao.observeAttemptQuestions(policy.studentScopeId, policy.contentScope.institutionId, attemptId.trim())
    }

    fun observeSubject(policy: StudentExperiencePolicy, subjectId: String): Flow<List<QuizAttemptEntity>> {
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) ||
            subjectId.isBlank()
        ) return emptyFlow()
        return dao.observeSubjectAttempts(policy.studentScopeId, policy.contentScope.institutionId, subjectId.trim())
    }

    fun observeCount(policy: StudentExperiencePolicy): Flow<Int> =
        if (!policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)) kotlinx.coroutines.flow.flowOf(0)
        else dao.observeAttemptCount(policy.studentScopeId, policy.contentScope.institutionId)

    private suspend fun <T> inDatabaseTransaction(block: suspend () -> T): T {
        val db = database ?: return block()
        return db.withTransaction { block() }
    }
}
