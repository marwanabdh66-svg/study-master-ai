package com.studymaster.ai.data.catalog

/**
 * Normalized metadata shared by school, university and vocational content.
 * A record is not official merely because it exists in the local catalogue.
 */
enum class ContentVerification {
    UNVERIFIED,
    SOURCE_CHECKED,
    OFFICIALLY_VERIFIED,
    OUTDATED,
    REJECTED
}

enum class ContentUsageRights {
    PUBLIC_DOMAIN,
    OPEN_LICENSE,
    PERMISSION_GRANTED,
    PERSONAL_USER_UPLOAD,
    UNKNOWN,
    RESTRICTED
}

enum class LocalFileState {
    NOT_AVAILABLE,
    NOT_DOWNLOADED,
    QUEUED,
    DOWNLOADING,
    PAUSED,
    DOWNLOADED,
    FAILED
}

data class AcademicIdentity(
    val institutionId: String,
    val institutionName: String,
    val track: EducationTrack,
    val regionName: String,
    val schoolSystem: SchoolSystem? = null,
    val collegeName: String? = null,
    val departmentName: String? = null,
    val programName: String? = null,
    val gradeOrLevel: String,
    val semester: String,
    val academicYear: String
) {
    fun isValid(): Boolean =
        institutionId.isNotBlank() &&
            institutionName.isNotBlank() &&
            gradeOrLevel.isNotBlank() &&
            semester.isNotBlank() &&
            academicYear.isNotBlank()
}

data class EducationResource(
    val resourceId: String,
    val academicIdentity: AcademicIdentity,
    val title: String,
    val resourceType: String,
    val sourceName: String?,
    val sourceUrl: String?,
    val edition: String?,
    val publishedYear: String?,
    val verification: ContentVerification = ContentVerification.UNVERIFIED,
    val usageRights: ContentUsageRights = ContentUsageRights.UNKNOWN,
    val fileState: LocalFileState = LocalFileState.NOT_DOWNLOADED,
    val fileSizeBytes: Long? = null,
    val checksumSha256: String? = null
) {
    fun canBePresentedAsOfficial(): Boolean =
        verification == ContentVerification.OFFICIALLY_VERIFIED &&
            !sourceName.isNullOrBlank() &&
            !sourceUrl.isNullOrBlank() &&
            !edition.isNullOrBlank()

    fun canBeDownloadedByPlatform(): Boolean =
        usageRights == ContentUsageRights.PUBLIC_DOMAIN ||
            usageRights == ContentUsageRights.OPEN_LICENSE ||
            usageRights == ContentUsageRights.PERMISSION_GRANTED

    fun belongsTo(institutionId: String): Boolean =
        academicIdentity.institutionId == institutionId
}

data class DownloadPackage(
    val packageId: String,
    val institutionId: String,
    val displayName: String,
    val resourceIds: List<String>,
    val totalBytes: Long?,
    val downloadedBytes: Long,
    val isPaused: Boolean
) {
    val progress: Float?
        get() = totalBytes?.takeIf { it > 0 }?.let {
            (downloadedBytes.toFloat() / it.toFloat()).coerceIn(0f, 1f)
        }
}


/** Exact identity of a school curriculum edition; system and year are not interchangeable. */
data class SchoolCurriculumKey(
    val schoolSystem: SchoolSystem,
    val governorate: String,
    val grade: String,
    val subject: String,
    val edition: String,
    val academicYear: String
) {
    fun isValid(): Boolean =
        schoolSystem != SchoolSystem.OTHER &&
            governorate.isNotBlank() && grade.isNotBlank() &&
            subject.isNotBlank() && edition.isNotBlank() && academicYear.isNotBlank()
}

/** Exact key for a university course within one institution and one approved plan. */
data class UniversityCourseKey(
    val institutionId: String,
    val college: String,
    val department: String,
    val program: String,
    val level: String,
    val semester: String,
    val academicYear: String,
    val courseCode: String
) {
    fun isValid(): Boolean =
        institutionId.isNotBlank() && college.isNotBlank() &&
            department.isNotBlank() && program.isNotBlank() &&
            level.isNotBlank() && semester.isNotBlank() &&
            academicYear.isNotBlank() && courseCode.isNotBlank()
}
