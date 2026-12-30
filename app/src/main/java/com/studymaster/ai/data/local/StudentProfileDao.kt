package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentProfileDao {
    @Query("SELECT * FROM student_profiles ORDER BY createdAt ASC")
    fun observeProfiles(): Flow<List<StudentProfileEntity>>

    @Query("SELECT * FROM student_profiles WHERE studentId = :studentId LIMIT 1")
    fun observeProfile(studentId: String): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profiles WHERE studentId = :studentId LIMIT 1")
    suspend fun getProfile(studentId: String): StudentProfileEntity?

    @Upsert
    suspend fun insertProfile(profile: StudentProfileEntity)

    /** Returns 0 when the profile is already locked or does not exist. */
    @Query("""
        UPDATE student_profiles SET
            displayName = :displayName,
            age = :age,
            educationStage = :educationStage,
            gradeLevel = :gradeLevel,
            educationType = :educationType,
            governorate = :governorate,
            schoolName = :schoolName,
            universityName = :universityName,
            facultyName = :facultyName,
            specialization = :specialization,
            academicLevel = :academicLevel,
            curriculumId = :curriculumId,
            preferredLanguage = :preferredLanguage,
            updatedAt = :updatedAt
        WHERE studentId = :studentId AND isLocked = 0
    """)
    suspend fun updateUnlockedProfile(
        studentId: String,
        displayName: String,
        age: Int?,
        educationStage: String,
        gradeLevel: String,
        educationType: String,
        governorate: String?,
        schoolName: String?,
        universityName: String?,
        facultyName: String?,
        specialization: String?,
        academicLevel: String?,
        curriculumId: String,
        preferredLanguage: String,
        updatedAt: Long = System.currentTimeMillis()
    ): Int

    @Query("UPDATE student_profiles SET isLocked = 1, updatedAt = :updatedAt WHERE studentId = :studentId AND isLocked = 0")
    suspend fun lockProfile(studentId: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM student_preferences WHERE studentId = :studentId")
    suspend fun deletePreferences(studentId: String): Int

    @Query("DELETE FROM student_profiles WHERE studentId = :studentId")
    suspend fun deleteProfile(studentId: String): Int

    @Upsert
    suspend fun savePreferences(preferences: StudentPreferenceEntity)

    @Query("SELECT * FROM student_preferences WHERE studentId = :studentId LIMIT 1")
    suspend fun getPreferences(studentId: String): StudentPreferenceEntity?
}
