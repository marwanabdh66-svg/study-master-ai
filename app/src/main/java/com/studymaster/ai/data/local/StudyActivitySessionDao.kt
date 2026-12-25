package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyActivitySessionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: StudyActivitySessionEntity)

    @Query("SELECT * FROM study_activity_sessions WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId ORDER BY startedAtEpochMillis DESC")
    fun observeSessions(studentScopeId: String, institutionId: String): Flow<List<StudyActivitySessionEntity>>

    @Query("SELECT * FROM study_activity_sessions WHERE sessionId = :sessionId AND studentScopeId = :studentScopeId AND institutionId = :institutionId LIMIT 1")
    suspend fun find(sessionId: String, studentScopeId: String, institutionId: String): StudyActivitySessionEntity?

    @Query("UPDATE study_activity_sessions SET status = 'PAUSED', updatedAtEpochMillis = :updatedAtEpochMillis WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND status = 'ACTIVE'")
    suspend fun pauseActiveForStudent(
        studentScopeId: String,
        institutionId: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query("UPDATE study_activity_sessions SET status = 'PAUSED', updatedAtEpochMillis = :updatedAtEpochMillis WHERE studentScopeId = :studentScopeId AND institutionId = :institutionId AND sourceType = :sourceType AND sourceId = :sourceId AND status = 'ACTIVE'")
    suspend fun pauseActiveForSource(
        studentScopeId: String,
        institutionId: String,
        sourceType: String,
        sourceId: String,
        updatedAtEpochMillis: Long
    ): Int

    @Query("UPDATE study_activity_sessions SET durationMillis = durationMillis + :durationDeltaMillis, updatedAtEpochMillis = :updatedAtEpochMillis, lastCheckpointId = :checkpointId WHERE sessionId = :sessionId AND studentScopeId = :studentScopeId AND institutionId = :institutionId AND status = 'ACTIVE' AND (lastCheckpointId IS NULL OR lastCheckpointId != :checkpointId) AND durationMillis <= :maximumDurationMillis - :durationDeltaMillis")
    suspend fun addCheckpoint(
        sessionId: String,
        studentScopeId: String,
        institutionId: String,
        checkpointId: String,
        durationDeltaMillis: Long,
        updatedAtEpochMillis: Long,
        maximumDurationMillis: Long
    ): Int

    @Query("UPDATE study_activity_sessions SET status = :status, updatedAtEpochMillis = :updatedAtEpochMillis, endedAtEpochMillis = :endedAtEpochMillis WHERE sessionId = :sessionId AND studentScopeId = :studentScopeId AND institutionId = :institutionId AND status = :expectedStatus")
    suspend fun transition(
        sessionId: String,
        studentScopeId: String,
        institutionId: String,
        expectedStatus: String,
        status: String,
        updatedAtEpochMillis: Long,
        endedAtEpochMillis: Long?
    ): Int
}
