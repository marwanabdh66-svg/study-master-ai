package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewCardDao {
    @Query("SELECT * FROM review_cards WHERE institutionId = :institutionId AND subjectId = :subjectId ORDER BY dueAtEpochMillis ASC")
    fun observeSubjectCards(institutionId: String, subjectId: String): Flow<List<ReviewCardEntity>>

    @Query("SELECT * FROM review_cards WHERE institutionId = :institutionId AND dueAtEpochMillis <= :now ORDER BY dueAtEpochMillis ASC")
    fun observeDueCards(institutionId: String, now: Long): Flow<List<ReviewCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: ReviewCardEntity)

    @Query("DELETE FROM review_cards WHERE institutionId = :institutionId AND cardId = :cardId")
    suspend fun delete(institutionId: String, cardId: String): Int
}
