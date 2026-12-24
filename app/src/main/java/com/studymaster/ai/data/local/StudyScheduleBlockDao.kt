package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyScheduleBlockDao {
    @Query("SELECT * FROM study_schedule_blocks WHERE studentScopeId = :studentScopeId ORDER BY dayOfWeek ASC, startMinute ASC")
    fun observeForStudent(studentScopeId: String): Flow<List<StudyScheduleBlockEntity>>

    @Query("DELETE FROM study_schedule_blocks WHERE studentScopeId = :studentScopeId")
    suspend fun deleteForStudent(studentScopeId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blocks: List<StudyScheduleBlockEntity>)

    @Transaction
    suspend fun replaceForStudent(studentScopeId: String, blocks: List<StudyScheduleBlockEntity>) {
        require(studentScopeId.isNotBlank())
        require(blocks.all { it.studentScopeId == studentScopeId && it.isValid() })
        deleteForStudent(studentScopeId)
        if (blocks.isNotEmpty()) insertAll(blocks)
    }
}
