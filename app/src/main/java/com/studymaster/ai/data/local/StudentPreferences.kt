package com.studymaster.ai.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studentDataStore by preferencesDataStore(name = "student_preferences")

data class StudentStudyProfile(
    val educationTrack: String = "",
    val region: String = "",
    val institutionId: String = "",
    val institutionName: String = "",
    val college: String = "",
    val department: String = "",
    val program: String = "",
    val level: String = "",
    val semester: String = "",
    val academicYear: String = ""
)

class StudentPreferences(private val context: Context) {
    private object Keys {
        val educationTrack = stringPreferencesKey("education_track")
        val region = stringPreferencesKey("region")
        val institutionId = stringPreferencesKey("institution_id")
        val institutionName = stringPreferencesKey("institution_name")
        val college = stringPreferencesKey("college")
        val department = stringPreferencesKey("department")
        val program = stringPreferencesKey("program")
        val level = stringPreferencesKey("level")
        val semester = stringPreferencesKey("semester")
        val academicYear = stringPreferencesKey("academic_year")
    }

    val profile: Flow<StudentStudyProfile> = context.studentDataStore.data.map { p ->
        StudentStudyProfile(
            educationTrack = p[Keys.educationTrack].orEmpty(),
            region = p[Keys.region].orEmpty(),
            institutionId = p[Keys.institutionId].orEmpty(),
            institutionName = p[Keys.institutionName].orEmpty(),
            college = p[Keys.college].orEmpty(),
            department = p[Keys.department].orEmpty(),
            program = p[Keys.program].orEmpty(),
            level = p[Keys.level].orEmpty(),
            semester = p[Keys.semester].orEmpty(),
            academicYear = p[Keys.academicYear].orEmpty()
        )
    }

    suspend fun saveProfile(profile: StudentStudyProfile) {
        context.studentDataStore.edit { p ->
            p[Keys.educationTrack] = profile.educationTrack
            p[Keys.region] = profile.region
            p[Keys.institutionId] = profile.institutionId
            p[Keys.institutionName] = profile.institutionName
            p[Keys.college] = profile.college
            p[Keys.department] = profile.department
            p[Keys.program] = profile.program
            p[Keys.level] = profile.level
            p[Keys.semester] = profile.semester
            p[Keys.academicYear] = profile.academicYear
        }
    }
}
