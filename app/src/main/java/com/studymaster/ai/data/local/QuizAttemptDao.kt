package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizAttemptDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts WHERE studentScopeId = :studentScopeId AND subjectId = :subjectId ORDER BY submittedAtEpochMillis DESC")
    fun observeSubjectAttempts(studentScopeId: String, subjectId: String): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuestionSnapshots(questions: List<QuizAttemptQuestionEntity>)

    @Query("""
        SELECT q.* FROM quiz_attempt_questions q
        INNER JOIN quiz_attempts a
          ON a.attemptId = q.attemptId AND a.studentScopeId = q.studentScopeId
        WHERE q.studentScopeId = :studentScopeId
          AND q.attemptId = :attemptId
        ORDER BY q.questionId ASC
    """)
    fun observeAttemptQuestions(
        studentScopeId: String,
        attemptId: String
    ): Flow<List<QuizAttemptQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE studentScopeId = :studentScopeId")
    fun observeAttemptCount(studentScopeId: String): Flow<Int>
}
