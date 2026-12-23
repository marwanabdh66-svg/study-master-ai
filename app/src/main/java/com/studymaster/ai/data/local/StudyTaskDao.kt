package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_tasks WHERE studentScopeId = :studentScopeId ORDER BY isCompleted ASC, dueAtEpochMillis ASC")
    fun observeTasks(studentScopeId: String): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_tasks WHERE studentScopeId = :studentScopeId AND isCompleted = 0 ORDER BY priority DESC, dueAtEpochMillis ASC")
    fun observePendingTasks(studentScopeId: String): Flow<List<StudyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: StudyTaskEntity)

    @Query("UPDATE study_tasks SET isCompleted = :completed, updatedAtEpochMillis = :updatedAt WHERE taskId = :taskId AND studentScopeId = :studentScopeId")
    suspend fun setCompleted(taskId: String, studentScopeId: String, completed: Boolean, updatedAt: Long): Int

    @Query("DELETE FROM study_tasks WHERE taskId = :taskId AND studentScopeId = :studentScopeId")
    suspend fun delete(taskId: String, studentScopeId: String): Int
}
