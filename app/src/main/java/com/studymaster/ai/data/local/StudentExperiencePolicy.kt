package com.studymaster.ai.data.local

/**
 * Resolves the student's learning experience from the saved academic profile.
 * Keep this policy independent from UI so every screen and content query can
 * apply the same eligibility rules.
 */
enum class StudentEducationKind {
    SCHOOL, UNIVERSITY, INSTITUTE, UNSET
}

data class StudentContentScope(
    val educationKind: StudentEducationKind,
    val region: String,
    val schoolSystem: String,
    val institutionId: String,
    val grade: String,
    val college: String,
    val department: String,
    val program: String,
    val level: String,
    val semester: String
)

data class StudentExperiencePolicy(
    val kind: StudentEducationKind,
    val isConfigured: Boolean,
    val showSchoolFields: Boolean,
    val showUniversityFields: Boolean,
    val showInstituteFields: Boolean,
    val allowSchoolResources: Boolean,
    val allowUniversityResources: Boolean,
    val allowInstituteResources: Boolean,
    val contentScope: StudentContentScope
) {
    fun allows(resourceKind: StudentEducationKind): Boolean {
        return when (resourceKind) {
            StudentEducationKind.SCHOOL -> allowSchoolResources
            StudentEducationKind.UNIVERSITY -> allowUniversityResources
            StudentEducationKind.INSTITUTE -> allowInstituteResources
            StudentEducationKind.UNSET -> false
        }
    }

    companion object {
        fun resolve(profile: StudentStudyProfile): StudentExperiencePolicy {
            val track = profile.educationTrack.trim().lowercase()
            val kind = when {
                track.contains("جامع") || track.contains("university") || track.contains("college") ->
                    StudentEducationKind.UNIVERSITY
                track.contains("معهد") || track.contains("institute") || track.contains("technical") ->
                    StudentEducationKind.INSTITUTE
                track.contains("مدرس") || track.contains("school") || track.contains("ابتد") ||
                    track.contains("إعداد") || track.contains("اعداد") || track.contains("ثانو") ->
                    StudentEducationKind.SCHOOL
                else -> StudentEducationKind.UNSET
            }
            val configured = when (kind) {
                StudentEducationKind.SCHOOL -> profile.grade.isNotBlank() &&
                    profile.region.isNotBlank() && profile.schoolSystem.isNotBlank()
                StudentEducationKind.UNIVERSITY -> profile.institutionId.isNotBlank() &&
                    profile.college.isNotBlank() && profile.program.isNotBlank() &&
                    profile.level.isNotBlank()
                StudentEducationKind.INSTITUTE -> profile.institutionId.isNotBlank() &&
                    profile.program.isNotBlank() && profile.level.isNotBlank()
                StudentEducationKind.UNSET -> false
            }
            return StudentExperiencePolicy(
                kind = kind,
                isConfigured = configured,
                showSchoolFields = kind == StudentEducationKind.SCHOOL,
                showUniversityFields = kind == StudentEducationKind.UNIVERSITY,
                showInstituteFields = kind == StudentEducationKind.INSTITUTE,
                allowSchoolResources = kind == StudentEducationKind.SCHOOL,
                allowUniversityResources = kind == StudentEducationKind.UNIVERSITY,
                allowInstituteResources = kind == StudentEducationKind.INSTITUTE,
                contentScope = StudentContentScope(
                    educationKind = kind,
                    region = profile.region.trim(),
                    schoolSystem = profile.schoolSystem.trim(),
                    institutionId = profile.institutionId.trim(),
                    grade = profile.grade.trim(),
                    college = profile.college.trim(),
                    department = profile.department.trim(),
                    program = profile.program.trim(),
                    level = profile.level.trim(),
                    semester = profile.semester.trim()
                )
            )
        }
    }
}
