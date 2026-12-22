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

    @Query("SELECT * FROM quiz_attempts WHERE institutionId = :institutionId AND subjectId = :subjectId ORDER BY submittedAtEpochMillis DESC")
    fun observeSubjectAttempts(institutionId: String, subjectId: String): Flow<List<QuizAttemptEntity>>

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE institutionId = :institutionId")
    fun observeAttemptCount(institutionId: String): Flow<Int>
}
