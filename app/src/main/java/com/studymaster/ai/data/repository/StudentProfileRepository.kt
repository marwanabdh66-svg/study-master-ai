package com.studymaster.ai.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.studymaster.ai.data.files.StudentFileStorage
import com.studymaster.ai.data.local.StudentPreferenceEntity
import com.studymaster.ai.data.local.StudentProfileEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Profile-scoped data boundary. Screens and ViewModels should depend on this
 * repository rather than Room DAOs or physical file paths.
 */
class StudentProfileRepository(context: Context) {
    private val appContext = context.applicationContext
    private val database = StudyDatabase.getInstance(appContext)
    private val dao = database.studentProfileDao()
    private val fileStorage = StudentFileStorage(appContext)

    fun observeProfiles(): Flow<List<StudentProfileEntity>> = dao.observeProfiles()

    fun observeProfile(studentId: String): Flow<StudentProfileEntity?> =
        dao.observeProfile(studentId)

    suspend fun createProfile(profile: StudentProfileEntity) {
        require(profile.studentId.isNotBlank())
        require(profile.displayName.isNotBlank())
        require(profile.educationStage.isNotBlank())
        require(profile.gradeLevel.isNotBlank())
        require(profile.curriculumId.isNotBlank())

        fileStorage.createStudentDirectories(profile.studentId)
        try {
            database.withTransaction {
                require(dao.getProfile(profile.studentId) == null) {
                    "A student profile with this identifier already exists"
                }
                dao.insertProfile(profile.copy(isLocked = false))
                if (dao.getPreferences(profile.studentId) == null) {
                    dao.savePreferences(StudentPreferenceEntity(studentId = profile.studentId))
                }
            }
        } catch (failure: Throwable) {
            fileStorage.deleteStudent(profile.studentId)
            throw failure
        }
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

    suspend fun savePreferences(preferences: StudentPreferenceEntity) {
        require(preferences.studentId.isNotBlank())
        require(dao.getProfile(preferences.studentId) != null) {
            "Student profile does not exist"
        }
        dao.savePreferences(preferences)
    }

    /**
     * Removes profile-owned rows in one SQLite transaction, then removes its
     * managed files. Shared institution/curriculum catalog data is retained.
     */
    suspend fun deleteProfile(studentId: String): Boolean {
        require(studentId.isNotBlank())
        val exists = dao.getProfile(studentId) != null
        if (!exists) return false

        database.withTransaction {
            database.studyBookDao().deleteForProfile(studentId)
            database.downloadTaskDao().deleteForProfile(studentId)
            database.readerProgressDao().deleteForProfile(studentId)
            database.bookNoteDao().deleteForProfile(studentId)
            database.readerBookmarkDao().deleteForProfile(studentId)
            database.readerHighlightDao().deleteForProfile(studentId)
            database.pdfHighlightDao().deleteForProfile(studentId)
            dao.deletePreferences(studentId)
            dao.deleteProfile(studentId)
        }
        return fileStorage.deleteStudent(studentId)
    }
}
