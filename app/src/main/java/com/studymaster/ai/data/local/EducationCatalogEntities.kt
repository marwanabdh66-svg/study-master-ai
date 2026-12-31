package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "educational_institutions",
    indices = [Index("countryCode"), Index("governorate"), Index("institutionType"), Index("normalizedName")]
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

@Entity(
    tableName = "education_curricula",
    indices = [Index("institutionId"), Index("countryCode"), Index("educationStage"), Index("gradeLevel"), Index("academicYear")]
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

@Entity(tableName = "education_subjects", indices = [Index("normalizedName"), Index("educationStage")])
data class EducationSubjectEntity(
    @PrimaryKey val subjectId: String,
    val nameAr: String,
    val nameEn: String?,
    val normalizedName: String,
    val educationStage: String?,
    val catalogVersion: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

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

/** Book metadata only; file bytes remain in app-private storage. */
@Entity(
    tableName = "catalog_books",
    indices = [Index("curriculumId"), Index("subjectId"), Index("institutionId"), Index("educationStage"), Index("sourceId")]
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
    val updatedAt: Long = System.currentTimeMillis(),
    val sourceId: String? = null,
    val downloadUrl: String? = null,
    val downloadFileName: String? = null,
    val downloadMimeType: String? = null,
    val downloadVerifiedAt: String? = null,
    @ColumnInfo(defaultValue = "'unknown'") val rightsStatus: String = "unknown",
    val rightsEvidenceUrl: String? = null,
    val sourceReportedSize: String? = null,
    val authors: String? = null,
    val publisher: String? = null,
    val publicationPlace: String? = null,
    val courseCode: String? = null,
    val studyLevel: String? = null,
    val semester: String? = null
)

@Entity(tableName = "catalog_state")
data class CatalogStateEntity(
    @PrimaryKey val catalogId: String,
    val datasetVersion: Long,
    val schemaVersion: Int,
    val installedAt: Long,
    val sourceLabel: String?,
    val contentChecksum: String?
)
