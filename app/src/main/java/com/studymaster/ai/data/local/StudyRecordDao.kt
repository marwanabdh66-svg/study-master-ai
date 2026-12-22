package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRecordDao {
    @Query("SELECT * FROM study_records WHERE institutionId = :institutionId ORDER BY levelName, semesterName, courseName")
    fun observeInstitutionRecords(institutionId: String): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records WHERE institutionId = :institutionId AND levelName = :level AND semesterName = :semester ORDER BY courseName")
    fun observeSemester(institutionId: String, level: String, semester: String): Flow<List<StudyRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<StudyRecord>)

    @Query("DELETE FROM study_records WHERE institutionId = :institutionId")
    suspend fun deleteInstitutionRecords(institutionId: String)
}
