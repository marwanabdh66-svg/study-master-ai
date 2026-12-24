package com.studymaster.ai.data.local

import com.studymaster.ai.normalizeStudentAgeInput
import com.studymaster.ai.data.catalog.SchoolSystem
import com.studymaster.ai.data.catalog.YemenEducationCatalog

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
    val studentId: String,
    val region: String,
    val schoolSystem: String,
    val schoolName: String,
    val institutionId: String,
    val grade: String,
    val college: String,
    val department: String,
    val program: String,
    val level: String,
    val semester: String,
    val academicYear: String
) {
    val stableId: String
        get() = listOf(
            studentId, educationKind.name, institutionId, region, schoolSystem, schoolName, grade,
            college, department, program, level, semester, academicYear
        ).joinToString("|") { it.trim().lowercase() }
}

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
    val studentScopeId: String
        get() = if (isConfigured && contentScope.studentId.isNotBlank()) contentScope.stableId else ""

    fun ownsStudentScope(studentScopeId: String): Boolean =
        isConfigured && studentScopeId.isNotBlank() && studentScopeId == this.studentScopeId

    fun ownsInstitutionScope(studentScopeId: String, institutionId: String): Boolean =
        ownsStudentScope(studentScopeId) && institutionId.isNotBlank() &&
            institutionId == contentScope.institutionId

    fun allows(resourceKind: StudentEducationKind): Boolean {
        return when (resourceKind) {
            StudentEducationKind.SCHOOL -> allowSchoolResources
            StudentEducationKind.UNIVERSITY -> allowUniversityResources
            StudentEducationKind.INSTITUTE -> allowInstituteResources
            StudentEducationKind.UNSET -> false
        }
    }


    /**
     * Fail-closed resource check. A resource is visible only when its track
     * and every applicable academic key match the saved student scope.
     */
    fun allows(record: StudyRecord): Boolean {
        val resourceTrack = record.educationTrack.trim().lowercase()
        val trackMatches = when (kind) {
            StudentEducationKind.SCHOOL ->
                resourceTrack.contains("school") || resourceTrack.contains("مدرس") ||
                    resourceTrack.contains("ابتد") || resourceTrack.contains("إعداد") ||
                    resourceTrack.contains("اعداد") || resourceTrack.contains("ثانو")
            StudentEducationKind.UNIVERSITY ->
                resourceTrack.contains("university") || resourceTrack.contains("جامع")
            StudentEducationKind.INSTITUTE ->
                resourceTrack.contains("institute") || resourceTrack.contains("technical") ||
                    resourceTrack.contains("معهد")
            StudentEducationKind.UNSET -> false
        }
        if (!isConfigured || !trackMatches) return false
        if (record.institutionId.isBlank() || record.institutionId != contentScope.institutionId) return false
        return when (kind) {
            StudentEducationKind.SCHOOL ->
                contentScope.institutionId.isNotBlank() &&
                    record.levelName.equals(contentScope.grade, ignoreCase = true) &&
                    record.programName.equals(contentScope.schoolSystem, ignoreCase = true) &&
                    (contentScope.academicYear.isBlank() ||
                        record.academicYear.equals(contentScope.academicYear, ignoreCase = true))
            StudentEducationKind.UNIVERSITY ->
                record.levelName.equals(contentScope.level, ignoreCase = true) &&
                    record.semesterName.equals(contentScope.semester, ignoreCase = true) &&
                    record.collegeName.equals(contentScope.college, ignoreCase = true) &&
                    record.departmentName.equals(contentScope.department, ignoreCase = true) &&
                    record.programName.equals(contentScope.program, ignoreCase = true) &&
                    (contentScope.academicYear.isBlank() ||
                        record.academicYear.equals(contentScope.academicYear, ignoreCase = true))
            StudentEducationKind.INSTITUTE ->
                record.levelName.equals(contentScope.level, ignoreCase = true) &&
                    record.programName.equals(contentScope.program, ignoreCase = true) &&
                    (contentScope.semester.isBlank() ||
                        record.semesterName.equals(contentScope.semester, ignoreCase = true)) &&
                    (contentScope.academicYear.isBlank() ||
                        record.academicYear.equals(contentScope.academicYear, ignoreCase = true))
            StudentEducationKind.UNSET -> false
        }
    }

    companion object {
        private fun hasValidStudentIdentity(profile: StudentStudyProfile): Boolean =
            profile.studentId.isNotBlank() &&
                profile.studentName.isNotBlank() &&
                normalizeStudentAgeInput(profile.studentAge).toIntOrNull()?.let { it in 3..100 } == true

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
                StudentEducationKind.SCHOOL -> hasValidStudentIdentity(profile) && profile.schoolName.isNotBlank() &&
                    profile.region in YemenEducationCatalog.governorates &&
                    profile.schoolSystem in setOf("صنعاء", "عدن") &&
                    profile.institutionId in setOf(
                        YemenEducationCatalog.schoolScopeId(
                            profile.region,
                            if (profile.schoolSystem == "صنعاء") SchoolSystem.SANAA else SchoolSystem.ADEN
                        ),
                        runCatching {
                            YemenEducationCatalog.schoolInstitutionId(
                                profile.region,
                                if (profile.schoolSystem == "صنعاء") SchoolSystem.SANAA else SchoolSystem.ADEN,
                                profile.schoolName
                            )
                        }.getOrDefault("")
                    ) && profile.grade in YemenEducationCatalog.schoolGrades
                StudentEducationKind.UNIVERSITY -> hasValidStudentIdentity(profile) &&
                    YemenEducationCatalog.isHigherEducationInstitution(profile.institutionId) &&
                    profile.college.isNotBlank() && profile.department.isNotBlank() &&
                    profile.program.isNotBlank() && profile.level.isNotBlank() &&
                    profile.semester.isNotBlank()
                StudentEducationKind.INSTITUTE -> hasValidStudentIdentity(profile) && YemenEducationCatalog.isInstituteInstitution(profile.institutionId) &&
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
                    studentId = profile.studentId.trim(),
                    region = profile.region.trim(),
                    schoolSystem = profile.schoolSystem.trim(),
                    schoolName = profile.schoolName.trim(),
                    institutionId = profile.institutionId.trim(),
                    grade = profile.grade.trim(),
                    college = profile.college.trim(),
                    department = profile.department.trim(),
                    program = profile.program.trim(),
                    level = profile.level.trim(),
                    semester = profile.semester.trim(),
                    academicYear = profile.academicYear.trim()
                )
            )
        }
    }
}
