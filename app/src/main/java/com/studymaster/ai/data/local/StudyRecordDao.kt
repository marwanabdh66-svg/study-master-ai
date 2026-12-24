package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRecordDao {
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
          AND downloadStudentScopeId = :studentScopeId
        ORDER BY courseName
    """)
    fun observeDownloadedStudentScope(
        institutionId: String,
        level: String,
        semester: String,
        college: String,
        department: String,
        program: String,
        academicYear: String,
        studentScopeId: String
    ): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records WHERE id = :recordId LIMIT 1")
    suspend fun findById(recordId: Long): StudyRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<StudyRecord>)

    @Query("UPDATE study_records SET downloadId = :downloadId, downloadStudentScopeId = :studentScopeId, isDownloaded = 0 WHERE id = :recordId AND institutionId = :institutionId AND verificationStatus IN ('SOURCE_CHECKED', 'OFFICIALLY_VERIFIED') AND usageRights IN ('PUBLIC_DOMAIN', 'OPEN_LICENSE', 'PERMISSION_GRANTED')")
    suspend fun setDownloadId(recordId: Long, institutionId: String, studentScopeId: String, downloadId: Long): Int

    @Query("UPDATE study_records SET isDownloaded = :downloaded WHERE id = :recordId AND institutionId = :institutionId AND downloadStudentScopeId = :studentScopeId AND verificationStatus != 'REJECTED' AND (:downloaded = 0 OR (usageRights IN ('PUBLIC_DOMAIN', 'OPEN_LICENSE', 'PERMISSION_GRANTED') AND verificationStatus IN ('SOURCE_CHECKED', 'OFFICIALLY_VERIFIED')))")
    suspend fun setDownloaded(recordId: Long, institutionId: String, studentScopeId: String, downloaded: Boolean): Int

    @Query("UPDATE study_records SET downloadId = NULL, downloadStudentScopeId = NULL, isDownloaded = 0 WHERE id = :recordId AND downloadStudentScopeId = :studentScopeId")
    suspend fun clearDownload(recordId: Long, studentScopeId: String): Int

    @Query("DELETE FROM study_records WHERE institutionId = :institutionId")
    suspend fun deleteInstitutionRecords(institutionId: String)
}
