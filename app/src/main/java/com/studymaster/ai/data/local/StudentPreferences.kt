package com.studymaster.ai.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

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
    val companionExperience: Int = 0,
    val studentId: String = ""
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
        val studentId = stringPreferencesKey("student_id")
        val companionExperience = stringPreferencesKey("companion_experience")
        val lastCompanionRewardDay = stringPreferencesKey("last_companion_reward_day")
    }

    val profile: Flow<StudentStudyProfile> = context.studentDataStore.data.map { p ->
        val base = StudentStudyProfile(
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
            studentId = p[Keys.studentId].orEmpty()
        )
        val scopeId = StudentExperiencePolicy.resolve(base).studentScopeId
        base.copy(
            companionExperience = if (scopeId.isBlank()) 0
            else p[scopedKey("companion_experience", scopeId)]?.toIntOrNull() ?: 0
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
            p[Keys.studentId] = profile.studentId.ifBlank { UUID.randomUUID().toString() }
        }
    }

    suspend fun claimDailyCompanionExperience(
        dayKey: String,
        studentScopeId: String,
        points: Int = 10
    ): Boolean {
        require(dayKey.isNotBlank()) { "dayKey is required" }
        require(studentScopeId.isNotBlank()) { "studentScopeId is required" }
        require(points > 0) { "points must be positive" }
        val experienceKey = scopedKey("companion_experience", studentScopeId)
        val rewardDayKey = scopedKey("last_companion_reward_day", studentScopeId)
        var awarded = false
        context.studentDataStore.edit { p ->
            if (p[rewardDayKey] != dayKey) {
                val current = p[experienceKey]?.toIntOrNull() ?: 0
                p[experienceKey] = (current + points).coerceAtMost(1000000).toString()
                p[rewardDayKey] = dayKey
                awarded = true
            }
        }
        return awarded
    }

    private fun scopedKey(prefix: String, studentScopeId: String) =
        stringPreferencesKey(prefix + "_" + scopeToken(studentScopeId))

    private fun scopeToken(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }
}
