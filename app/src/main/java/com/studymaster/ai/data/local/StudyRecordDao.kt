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

    @Query("""
        SELECT * FROM study_records
        WHERE institutionId = :institutionId
          AND levelName = :level
          AND semesterName = :semester
          AND COALESCE(collegeName, '') = :college
          AND COALESCE(departmentName, '') = :department
          AND programName = :program
          AND (:academicYear = '' OR academicYear = :academicYear)
        ORDER BY courseName
    """)
    fun observeStudentScope(
        institutionId: String,
        level: String,
        semester: String,
        college: String,
        department: String,
        program: String,
        academicYear: String
    ): Flow<List<StudyRecord>>

    @Query("""
        SELECT * FROM study_records
        WHERE institutionId = :institutionId
          AND levelName = :level
          AND semesterName = :semester
          AND COALESCE(collegeName, '') = :college
          AND COALESCE(departmentName, '') = :department
          AND programName = :program
          AND (:academicYear = '' OR academicYear = :academicYear)
          AND (courseName LIKE '%' || :query || '%' OR courseCode LIKE '%' || :query || '%')
        ORDER BY courseName
    """)
    fun searchStudentScope(
        institutionId: String,
        level: String,
        semester: String,
        college: String,
        department: String,
        program: String,
        academicYear: String,
        query: String
    ): Flow<List<StudyRecord>>

    @Query("""
        SELECT * FROM study_records
        WHERE institutionId = :institutionId
          AND levelName = :level
          AND semesterName = :semester
          AND COALESCE(collegeName, '') = :college
          AND COALESCE(departmentName, '') = :department
          AND programName = :program
          AND (:academicYear = '' OR academicYear = :academicYear)
          AND isDownloaded = 1
        ORDER BY courseName
    """)
    fun observeDownloadedStudentScope(
        institutionId: String,
        level: String,
        semester: String,
        college: String,
        department: String,
        program: String,
        academicYear: String
    ): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records WHERE institutionId = :institutionId AND levelName = :level AND semesterName = :semester ORDER BY courseName")
    fun observeSemester(institutionId: String, level: String, semester: String): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records WHERE institutionId = :institutionId AND (courseName LIKE '%' || :query || '%' OR courseCode LIKE '%' || :query || '%') ORDER BY courseName")
    fun searchInstitution(institutionId: String, query: String): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records WHERE institutionId = :institutionId AND isDownloaded = 1 ORDER BY courseName")
    fun observeDownloaded(institutionId: String): Flow<List<StudyRecord>>

    @Query("SELECT COUNT(*) FROM study_records WHERE institutionId = :institutionId")
    fun observeInstitutionCount(institutionId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<StudyRecord>)

    @Query("UPDATE study_records SET isDownloaded = :downloaded WHERE id = :recordId AND institutionId = :institutionId AND verificationStatus != 'REJECTED' AND (:downloaded = 0 OR usageRights IN ('PUBLIC_DOMAIN', 'OPEN_LICENSE', 'PERMISSION_GRANTED'))")
    suspend fun setDownloaded(recordId: Long, institutionId: String, downloaded: Boolean): Int

    @Query("DELETE FROM study_records WHERE institutionId = :institutionId")
    suspend fun deleteInstitutionRecords(institutionId: String)
}
