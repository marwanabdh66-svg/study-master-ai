package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Offline-first student profile. Profile fields are frozen after confirmation;
 * a new profile is created when another student is added on this device.
 */
@Entity(
    tableName = "student_profiles",
    indices = [Index("educationStage"), Index("governorate"), Index("curriculumId")]
)
data class StudentProfileEntity(
    @PrimaryKey val studentId: String,
    val displayName: String,
    val age: Int?,
    val educationStage: String,
    val gradeLevel: String,
    val educationType: String,
    val countryCode: String = "YE",
    val governorate: String?,
    val schoolName: String?,
    val universityName: String?,
    val facultyName: String?,
    val specialization: String?,
    val academicLevel: String?,
    val curriculumId: String,
    val preferredLanguage: String = "ar",
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_preferences")
data class StudentPreferenceEntity(
    @PrimaryKey val studentId: String,
    val themeId: String = "default",
    val companionGender: String = "male",
    val textScale: Float = 1.0f,
    val notificationsEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)
