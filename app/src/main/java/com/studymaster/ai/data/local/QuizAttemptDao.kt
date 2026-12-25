package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts WHERE attemptId = :attemptId AND studentScopeId = :studentScopeId AND institutionId = :institutionId LIMIT 1")
    suspend fun findAttempt(attemptId: String, studentScopeId: String, institutionId: String): QuizAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND subjectId = :subjectId ORDER BY submittedAtEpochMillis DESC")
    fun observeSubjectAttempts(studentScopeId: String, institutionId: String, subjectId: String): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuestionSnapshots(questions: List<QuizAttemptQuestionEntity>)

    @Query("""
        SELECT q.* FROM quiz_attempt_questions q
        INNER JOIN quiz_attempts a
          ON a.attemptId = q.attemptId
          AND a.studentScopeId = q.studentScopeId
          AND a.institutionId = :institutionId
        WHERE q.studentScopeId = :studentScopeId
          AND q.attemptId = :attemptId
        ORDER BY q.questionOrder ASC, q.questionId ASC
    """)
    fun observeAttemptQuestions(
        studentScopeId: String,
        institutionId: String,
        attemptId: String
    ): Flow<List<QuizAttemptQuestionEntity>>

    @Query("""
        SELECT q.* FROM quiz_attempt_questions q
        INNER JOIN quiz_attempts a
          ON a.attemptId = q.attemptId
          AND a.studentScopeId = q.studentScopeId
          AND a.institutionId = :institutionId
        WHERE q.studentScopeId = :studentScopeId
          AND q.attemptId = :attemptId
        ORDER BY q.questionOrder ASC, q.questionId ASC
    """)
    suspend fun findAttemptQuestions(
        studentScopeId: String,
        institutionId: String,
        attemptId: String
    ): List<QuizAttemptQuestionEntity>

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId")
    fun observeAttemptCount(studentScopeId: String, institutionId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraftQuestions(questions: List<QuizDraftQuestionEntity>)

    @Query("SELECT * FROM quiz_draft_questions WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND attemptId = :attemptId ORDER BY questionOrder ASC")
    fun observeDraftQuestions(studentScopeId: String, institutionId: String, attemptId: String): Flow<List<QuizDraftQuestionEntity>>

    @Query("UPDATE quiz_draft_questions SET selectedOptionIndex = :selectedOptionIndex, updatedAtEpochMillis = :updatedAtEpochMillis WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND attemptId = :attemptId AND questionId = :questionId")
    suspend fun updateDraftAnswer(studentScopeId: String, institutionId: String, attemptId: String, questionId: String, selectedOptionIndex: Int, updatedAtEpochMillis: Long): Int

    @Query("UPDATE quiz_draft_questions SET remainingSeconds = :remainingSeconds, updatedAtEpochMillis = :updatedAtEpochMillis WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND attemptId = :attemptId")
    suspend fun updateDraftRemainingTime(studentScopeId: String, institutionId: String, attemptId: String, remainingSeconds: Int, updatedAtEpochMillis: Long): Int

    @Query("DELETE FROM quiz_draft_questions WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND attemptId = :attemptId")
    suspend fun deleteDraft(studentScopeId: String, institutionId: String, attemptId: String): Int

    @Query("SELECT DISTINCT attemptId FROM quiz_draft_questions WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND subjectId = :subjectId ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    suspend fun findLatestDraftId(studentScopeId: String, institutionId: String, subjectId: String): String?
}
