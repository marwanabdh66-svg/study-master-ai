package com.studymaster.ai.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studentDataStore by preferencesDataStore(name = "student_preferences")

data class StudentStudyProfile(
    val studentName: String = "",
    val studentAge: String = "",
    val educationTrack: String = "",
    val region: String = "",
    val schoolSystem: String = "",
    val institutionId: String = "",
    val institutionName: String = "",
    val schoolName: String = "",
    val college: String = "",
    val department: String = "",
    val program: String = "",
    val grade: String = "",
    val level: String = "",
    val semester: String = "",
    val academicYear: String = "",
    val companionExperience: Int = 0
)

class StudentPreferences(private val context: Context) {
    private object Keys {
        val studentName = stringPreferencesKey("student_name")
        val studentAge = stringPreferencesKey("student_age")
        val educationTrack = stringPreferencesKey("education_track")
        val region = stringPreferencesKey("region")
        val schoolSystem = stringPreferencesKey("school_system")
        val institutionId = stringPreferencesKey("institution_id")
        val institutionName = stringPreferencesKey("institution_name")
        val schoolName = stringPreferencesKey("school_name")
        val college = stringPreferencesKey("college")
        val department = stringPreferencesKey("department")
        val program = stringPreferencesKey("program")
        val grade = stringPreferencesKey("grade")
        val level = stringPreferencesKey("level")
        val semester = stringPreferencesKey("semester")
        val academicYear = stringPreferencesKey("academic_year")
        val companionExperience = stringPreferencesKey("companion_experience")
        val lastCompanionRewardDay = stringPreferencesKey("last_companion_reward_day")
    }

    val profile: Flow<StudentStudyProfile> = context.studentDataStore.data.map { p ->
        StudentStudyProfile(
            studentName = p[Keys.studentName].orEmpty(),
            studentAge = p[Keys.studentAge].orEmpty(),
            educationTrack = p[Keys.educationTrack].orEmpty(),
            region = p[Keys.region].orEmpty(),
            schoolSystem = p[Keys.schoolSystem].orEmpty(),
            institutionId = p[Keys.institutionId].orEmpty(),
            institutionName = p[Keys.institutionName].orEmpty(),
            schoolName = p[Keys.schoolName].orEmpty(),
            college = p[Keys.college].orEmpty(),
            department = p[Keys.department].orEmpty(),
            program = p[Keys.program].orEmpty(),
            grade = p[Keys.grade].orEmpty(),
            level = p[Keys.level].orEmpty(),
            semester = p[Keys.semester].orEmpty(),
            academicYear = p[Keys.academicYear].orEmpty(),
            companionExperience = p[Keys.companionExperience]?.toIntOrNull() ?: 0
        )
    }

    suspend fun saveProfile(profile: StudentStudyProfile) {
        context.studentDataStore.edit { p ->
            p[Keys.studentName] = profile.studentName
            p[Keys.studentAge] = profile.studentAge
            p[Keys.educationTrack] = profile.educationTrack
            p[Keys.region] = profile.region
            p[Keys.schoolSystem] = profile.schoolSystem
            p[Keys.institutionId] = profile.institutionId
            p[Keys.institutionName] = profile.institutionName
            p[Keys.schoolName] = profile.schoolName
            p[Keys.college] = profile.college
            p[Keys.department] = profile.department
            p[Keys.program] = profile.program
            p[Keys.grade] = profile.grade
            p[Keys.level] = profile.level
            p[Keys.semester] = profile.semester
            p[Keys.academicYear] = profile.academicYear
        }
    }

    suspend fun claimDailyCompanionExperience(dayKey: String, points: Int = 10): Boolean {
        require(dayKey.isNotBlank()) { "dayKey is required" }
        require(points > 0) { "points must be positive" }
        var awarded = false
        context.studentDataStore.edit { p ->
            if (p[Keys.lastCompanionRewardDay] != dayKey) {
                val current = p[Keys.companionExperience]?.toIntOrNull() ?: 0
                p[Keys.companionExperience] = (current + points).coerceAtMost(1000000).toString()
                p[Keys.lastCompanionRewardDay] = dayKey
                awarded = true
            }
        }
        return awarded
    }
}
