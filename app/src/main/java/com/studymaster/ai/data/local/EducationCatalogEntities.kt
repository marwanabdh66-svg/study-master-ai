package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Offline catalog of educational institutions. This is reference data shared
 * by profiles on the device, not a student's private profile record.
 */
@Entity(
    tableName = "educational_institutions",
    indices = [
        Index("countryCode"),
        Index("governorate"),
        Index("institutionType"),
        Index("normalizedName")
    ]
)
data class EducationalInstitutionEntity(
    @PrimaryKey val institutionId: String,
    val name: String,
    val normalizedName: String,
    val institutionType: String,
    @ColumnInfo(defaultValue = "'YE'") val countryCode: String = "YE",
    val governorate: String?,
    val district: String?,
    val address: String?,
    val isActive: Boolean = true,
    val sourceReference: String?,
    val sourceId: String? = null,
    val sourcePublishedAt: String? = null,
    val catalogVersion: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Curriculum metadata is stored locally and can be filtered without internet. */
@Entity(
    tableName = "education_curricula",
    indices = [
        Index("institutionId"),
        Index("countryCode"),
        Index("educationStage"),
        Index("gradeLevel"),
        Index("academicYear")
    ]
)
data class EducationCurriculumEntity(
    @PrimaryKey val curriculumId: String,
    val institutionId: String?,
    val name: String,
    @ColumnInfo(defaultValue = "'YE'") val countryCode: String = "YE",
    val educationType: String,
    val educationStage: String,
    val gradeLevel: String,
    val academicYear: String?,
    @ColumnInfo(defaultValue = "'ar'") val languageCode: String = "ar",
    val isActive: Boolean = true,
    val sourceReference: String?,
    val catalogVersion: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Subject catalog entries can be reused by multiple curricula. */
@Entity(
    tableName = "education_subjects",
    indices = [Index("normalizedName"), Index("educationStage")]
)
data class EducationSubjectEntity(
    @PrimaryKey val subjectId: String,
    val nameAr: String,
    val nameEn: String?,
    val normalizedName: String,
    val educationStage: String?,
    val catalogVersion: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Ordered mapping between a curriculum and its subjects. */
@Entity(
    tableName = "curriculum_subjects",
    primaryKeys = ["curriculumId", "subjectId"],
    indices = [Index("subjectId"), Index("curriculumId", "sortOrder")]
)
data class CurriculumSubjectEntity(
    val curriculumId: String,
    val subjectId: String,
    val sortOrder: Int,
    val isRequired: Boolean = true,
    val catalogVersion: Long
)

/**
 * Catalog metadata for books. Actual book bytes stay in managed app-private
 * files; this table only stores metadata and relative paths.
 */
@Entity(
    tableName = "catalog_books",
    indices = [
        Index("curriculumId"),
        Index("subjectId"),
        Index("institutionId"),
        Index("educationStage")
    ]
)
data class CatalogBookEntity(
    @PrimaryKey val bookId: String,
    val curriculumId: String,
    val subjectId: String,
    val institutionId: String?,
    val title: String,
    val educationStage: String,
    val gradeLevel: String,
    @ColumnInfo(defaultValue = "'ar'") val languageCode: String = "ar",
    val edition: String?,
    val publicationYear: Int?,
    val format: String,
    val sourceReference: String?,
    val usageRights: String?,
    val expectedSha256: String?,
    val expectedSizeBytes: Long?,
    val localRelativePath: String?,
    val isDownloaded: Boolean = false,
    val catalogVersion: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Tracks which versioned catalog dataset has been installed on this device. */
@Entity(tableName = "catalog_state")
data class CatalogStateEntity(
    @PrimaryKey val catalogId: String,
    val datasetVersion: Long,
    val schemaVersion: Int,
    val installedAt: Long,
    val sourceLabel: String?,
    val contentChecksum: String?
)
