package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local metadata for a course resource. Actual files are stored separately
 * and must be licensed/verified before being offered for download.
 */
@Entity(
    tableName = "study_records",
    indices = [Index(value = ["institutionId", "collegeName", "departmentName", "programName", "courseCode", "academicYear", "levelName", "semesterName"], unique = true)]
)
data class StudyRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: String,
    val institutionName: String,
    val educationTrack: String,
    val collegeName: String? = null,
    val departmentName: String? = null,
    val programName: String? = null,
    val levelName: String,
    val semesterName: String,
    val academicYear: String,
    val courseCode: String,
    val courseName: String,
    val sourceUrl: String? = null,
    val sourcePublisher: String? = null,
    val edition: String? = null,
    val verificationStatus: String = "NEEDS_VERIFICATION",
    val usageRights: String = "UNKNOWN",
    val isDownloaded: Boolean = false,
    val updatedAtEpochMillis: Long,
    val downloadId: Long? = null,
    val downloadStudentScopeId: String? = null,
    /** Optional sidecar manifest; digest must come from trusted catalogue metadata. */
    val interactiveManifestUrl: String? = null,
    val interactiveManifestSha256: String? = null,
    /** Trusted catalogue digest for the primary book/resource file. */
    val contentSha256: String? = null
)
