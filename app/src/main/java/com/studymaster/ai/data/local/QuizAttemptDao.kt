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

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE studentScopeId = :studentScopeId")
    fun observeAttemptCount(studentScopeId: String): Flow<Int>
}
