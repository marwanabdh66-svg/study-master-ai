package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.data.local.StudentPreferenceEntity
import com.studymaster.ai.data.local.StudentProfileEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow

/** Local student-profile operations. No network or external server is required. */
class StudentProfileRepository(context: Context) {
    private val dao = StudyDatabase.getInstance(context.applicationContext).studentProfileDao()

    fun observeProfiles(): Flow<List<StudentProfileEntity>> = dao.observeProfiles()

    fun observeProfile(studentId: String): Flow<StudentProfileEntity?> =
        dao.observeProfile(studentId)

    suspend fun createProfile(profile: StudentProfileEntity) {
        require(profile.studentId.isNotBlank())
        require(profile.displayName.isNotBlank())
        require(profile.educationStage.isNotBlank())
        require(profile.gradeLevel.isNotBlank())
        require(profile.curriculumId.isNotBlank())
        dao.insertProfile(profile.copy(isLocked = false))
    }

    suspend fun confirmProfile(studentId: String): Boolean =
        dao.lockProfile(studentId) == 1

    suspend fun updateBeforeConfirmation(profile: StudentProfileEntity): Boolean {
        if (profile.isLocked) return false
        return dao.updateUnlockedProfile(
            studentId = profile.studentId,
            displayName = profile.displayName,
            age = profile.age,
            educationStage = profile.educationStage,
            gradeLevel = profile.gradeLevel,
            educationType = profile.educationType,
            governorate = profile.governorate,
            schoolName = profile.schoolName,
            universityName = profile.universityName,
            facultyName = profile.facultyName,
            specialization = profile.specialization,
            academicLevel = profile.academicLevel,
            curriculumId = profile.curriculumId,
            preferredLanguage = profile.preferredLanguage
        ) == 1
    }

    suspend fun savePreferences(preferences: StudentPreferenceEntity) =
        dao.savePreferences(preferences)

    suspend fun deleteProfile(studentId: String): Boolean =
        dao.deleteProfile(studentId) == 1
}
