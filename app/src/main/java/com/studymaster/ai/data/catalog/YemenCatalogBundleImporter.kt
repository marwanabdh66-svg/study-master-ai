package com.studymaster.ai.data.catalog

import android.content.Context
import com.studymaster.ai.data.local.CatalogBookEntity
import com.studymaster.ai.data.local.CatalogStateEntity
import com.studymaster.ai.data.local.CurriculumSubjectEntity
import com.studymaster.ai.data.local.EducationCurriculumEntity
import com.studymaster.ai.data.local.EducationSubjectEntity
import com.studymaster.ai.data.local.EducationalInstitutionEntity
import com.studymaster.ai.data.local.StudyDatabase
import com.studymaster.ai.data.repository.EducationCatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.util.zip.CRC32

/**
 * Installs a versioned catalog bundle into the shared local reference tables.
 *
 * The importer only performs upserts through the catalog repository. It never
 * deletes institutions, curricula, subjects, books, student profiles, or reader
 * data. A later release can add new records without resetting student data.
 */
class YemenCatalogBundleImporter(context: Context) {
    companion object {
        private const val BUNDLE_ASSET = "catalog/yemen-initial-v44.json"
        private const val MAX_BUNDLE_BYTES = 20 * 1024 * 1024
        private const val SUPPORTED_FORMAT_VERSION = 1
        private const val DATABASE_SCHEMA_VERSION = 12
        private const val CATALOG_ID = "yemen-initial"
    }

    private val appContext = context.applicationContext
    private val repository = EducationCatalogRepository(appContext)

    suspend fun installBundledCatalog(): CatalogInstallResult = withContext(Dispatchers.IO) {
        // Install provenance first because book rows validate their source IDs.
        try {
            YemenContentSourceImporter(appContext).installBundledSources()
        } catch (error: Exception) {
            val detail = error.message ?: "لا توجد رسالة تفصيلية"
            throw IllegalStateException(
                "مرحلة تثبيت مصادر المحتوى فشلت (${error.javaClass.simpleName}): $detail",
                error
            )
        }

        try {
            appContext.assets.open(BUNDLE_ASSET).use { installFrom(it) }
        } catch (error: Exception) {
            val detail = error.message ?: "لا توجد رسالة تفصيلية"
            throw IllegalStateException(
                "مرحلة استيراد دليل المؤسسات والمناهج فشلت (${error.javaClass.simpleName}): $detail",
                error
            )
        }
    }

    /**
     * This stream entry point also supports future bundles selected by the user
     * through Android's file picker; it does not require an internet connection.
     */
    suspend fun installFrom(input: InputStream): CatalogInstallResult = withContext(Dispatchers.IO) {
        val bytes = input.use { stream ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val read = stream.read(buffer)
                if (read < 0) break
                require(output.size() + read <= MAX_BUNDLE_BYTES) {
                    "Catalog bundle exceeds the supported size"
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        }

        val root = JSONObject(String(bytes, Charsets.UTF_8))
        val manifest = root.getJSONObject("manifest")
        val payload = root.getJSONObject("payload")

        require(manifest.getInt("formatVersion") == SUPPORTED_FORMAT_VERSION) {
            "Unsupported catalog bundle format"
        }
        require(manifest.getString("catalogId") == CATALOG_ID) {
            "This catalog bundle is not the Yemen catalog"
        }
        val datasetVersion = manifest.getLong("datasetVersion")
        require(datasetVersion > 0L) { "Invalid catalog version" }

        val minSchema = manifest.getInt("minSchemaVersion")
        val maxSchema = manifest.getInt("maxSchemaVersion")
        require(DATABASE_SCHEMA_VERSION in minSchema..maxSchema) {
            "Catalog bundle is incompatible with this app database version"
        }

        val expectedChecksum = manifest.getString("payloadChecksum")
        require(expectedChecksum.startsWith("crc32:")) { "Catalog checksum is missing" }
        val actualChecksum = crc32(canonicalJson(payload).toByteArray(Charsets.UTF_8))
        require(expectedChecksum.equals(actualChecksum, ignoreCase = true)) {
            "Catalog checksum validation failed (expected $expectedChecksum, calculated $actualChecksum)"
        }

        val current = repository.getInstalledVersion(CATALOG_ID)
        if (current != null) {
            require(datasetVersion >= current.datasetVersion) {
                "This catalog release is older than the installed release"
            }
            if (datasetVersion == current.datasetVersion &&
                current.contentChecksum == expectedChecksum
            ) {
                return@withContext CatalogInstallResult(
                    datasetVersion = datasetVersion,
                    institutionsAddedOrUpdated = 0,
                    curriculaAddedOrUpdated = 0,
                    alreadyInstalled = true
                )
            }
            // If the same version is stored with a different checksum, reinstall
            // this validated bundled release through the repository's upsert-only
            // transaction. Do not block startup or delete student/reader data.
        }

        val institutions = payload.getJSONArray("institutions").toEntities { item ->
            EducationalInstitutionEntity(
                institutionId = item.getString("institutionId"),
                name = item.getString("name"),
                normalizedName = item.getString("normalizedName"),
                institutionType = item.getString("institutionType"),
                countryCode = item.getString("countryCode"),
                governorate = item.nullableString("governorate"),
                district = item.nullableString("district"),
                address = item.nullableString("address"),
                isActive = item.getBoolean("isActive"),
                sourceReference = item.nullableString("sourceReference"),
                sourceId = item.nullableString("sourceId"),
                sourcePublishedAt = item.nullableString("sourcePublishedAt"),
                catalogVersion = item.getLong("catalogVersion"),
                updatedAt = item.getLong("updatedAt")
            )
        }

        val curricula = payload.getJSONArray("curricula").toEntities { item ->
            EducationCurriculumEntity(
                curriculumId = item.getString("curriculumId"),
                institutionId = item.nullableString("institutionId"),
                name = item.getString("name"),
                countryCode = item.getString("countryCode"),
                educationType = item.getString("educationType"),
                educationStage = item.getString("educationStage"),
                gradeLevel = item.getString("gradeLevel"),
                academicYear = item.nullableString("academicYear"),
                languageCode = item.getString("languageCode"),
                isActive = item.getBoolean("isActive"),
                sourceReference = item.nullableString("sourceReference"),
                catalogVersion = item.getLong("catalogVersion"),
                updatedAt = item.getLong("updatedAt")
            )
        }

        val subjects = payload.getJSONArray("subjects").toEntities { item ->
            EducationSubjectEntity(
                subjectId = item.getString("subjectId"),
                nameAr = item.getString("nameAr"),
                nameEn = item.nullableString("nameEn"),
                normalizedName = item.getString("normalizedName"),
                educationStage = item.nullableString("educationStage"),
                catalogVersion = item.getLong("catalogVersion"),
                updatedAt = item.getLong("updatedAt")
            )
        }

        val curriculumSubjects = payload.getJSONArray("curriculumSubjects").toEntities { item ->
            CurriculumSubjectEntity(
                curriculumId = item.getString("curriculumId"),
                subjectId = item.getString("subjectId"),
                sortOrder = item.getInt("sortOrder"),
                isRequired = item.getBoolean("isRequired"),
                catalogVersion = item.getLong("catalogVersion")
            )
        }

        val books = payload.getJSONArray("books").toEntities { item ->
            CatalogBookEntity(
                bookId = item.getString("bookId"),
                curriculumId = item.getString("curriculumId"),
                subjectId = item.getString("subjectId"),
                institutionId = item.nullableString("institutionId"),
                title = item.getString("title"),
                educationStage = item.getString("educationStage"),
                gradeLevel = item.getString("gradeLevel"),
                languageCode = item.getString("languageCode"),
                edition = item.nullableString("edition"),
                publicationYear = item.nullableInt("publicationYear"),
                format = item.getString("format"),
                sourceReference = item.nullableString("sourceReference"),
                usageRights = item.nullableString("usageRights"),
                expectedSha256 = item.nullableString("expectedSha256"),
                expectedSizeBytes = item.nullableLong("expectedSizeBytes"),
                localRelativePath = item.nullableString("localRelativePath"),
                isDownloaded = item.getBoolean("isDownloaded"),
                catalogVersion = item.getLong("catalogVersion"),
                updatedAt = item.getLong("updatedAt"),
                sourceId = item.nullableString("sourceId"),
                downloadUrl = item.nullableString("downloadUrl"),
                downloadFileName = item.nullableString("downloadFileName"),
                downloadMimeType = item.nullableString("downloadMimeType"),
                downloadVerifiedAt = item.nullableString("downloadVerifiedAt"),
                rightsStatus = item.optString("rightsStatus", "unknown"),
                rightsEvidenceUrl = item.nullableString("rightsEvidenceUrl"),
                sourceReportedSize = item.nullableString("sourceReportedSize"),
                authors = item.nullableString("authors"),
                publisher = item.nullableString("publisher"),
                publicationPlace = item.nullableString("publicationPlace"),
                courseCode = item.nullableString("courseCode"),
                studyLevel = item.nullableString("studyLevel"),
                semester = item.nullableString("semester")
            )
        }

        val unknownSourceIds = books.mapNotNull { it.sourceId }.distinct()
            .filter { repository.getContentSource(it) == null }
        require(unknownSourceIds.isEmpty()) {
            "Book record references an unknown content source"
        }

        validateRecords(
            datasetVersion,
            institutions,
            curricula,
            subjects,
            curriculumSubjects,
            books
        )

        val state = CatalogStateEntity(
            catalogId = CATALOG_ID,
            datasetVersion = datasetVersion,
            schemaVersion = DATABASE_SCHEMA_VERSION,
            installedAt = System.currentTimeMillis(),
            sourceLabel = "Yemen initial education catalog",
            contentChecksum = expectedChecksum
        )

        repository.installValidatedRelease(
            institutions = institutions,
            curricula = curricula,
            subjects = subjects,
            curriculumSubjects = curriculumSubjects,
            books = books,
            state = state
        )

        CatalogInstallResult(
            datasetVersion = datasetVersion,
            institutionsAddedOrUpdated = institutions.size,
            curriculaAddedOrUpdated = curricula.size,
            alreadyInstalled = false
        )
    }

    private fun validateRecords(
        version: Long,
        institutions: List<EducationalInstitutionEntity>,
        curricula: List<EducationCurriculumEntity>,
        subjects: List<EducationSubjectEntity>,
        curriculumSubjects: List<CurriculumSubjectEntity>,
        books: List<CatalogBookEntity>
    ) {
        require(institutions.map { it.institutionId }.distinct().size == institutions.size) {
            "Duplicate institution identifiers"
        }
        require(curricula.map { it.curriculumId }.distinct().size == curricula.size) {
            "Duplicate curriculum identifiers"
        }
        require(subjects.map { it.subjectId }.distinct().size == subjects.size) {
            "Duplicate subject identifiers"
        }
        require(curriculumSubjects.map { it.curriculumId to it.subjectId }.distinct().size ==
            curriculumSubjects.size) { "Duplicate curriculum-subject links" }
        require(books.map { it.bookId }.distinct().size == books.size) {
            "Duplicate book identifiers"
        }

        val institutionIds = institutions.map { it.institutionId }.toSet()
        val curriculumIds = curricula.map { it.curriculumId }.toSet()
        val subjectIds = subjects.map { it.subjectId }.toSet()

        require(institutions.all {
            it.catalogVersion in 1L..version && it.countryCode == "YE" &&
                it.name.isNotBlank() && !it.sourceReference.isNullOrBlank() &&
                (it.institutionType != "school" ||
                    (!it.sourceId.isNullOrBlank() &&
                        it.sourcePublishedAt?.matches(Regex("\\d{4}-\\d{2}(-\\d{2})?")) == true))
        }) { "Invalid institution record or missing dated school provenance" }
        require(curricula.all {
            it.catalogVersion in 1L..version && it.countryCode == "YE" &&
                it.name.isNotBlank() &&
                (it.institutionId == null || it.institutionId in institutionIds)
        }) { "Invalid curriculum record or institution reference" }
        require(subjects.all { it.catalogVersion in 1L..version && it.nameAr.isNotBlank() }) {
            "Invalid subject record"
        }
        require(curriculumSubjects.all {
            it.catalogVersion in 1L..version &&
                it.curriculumId in curriculumIds && it.subjectId in subjectIds
        }) { "Curriculum subject link references a missing record" }
        require(books.all {
            it.catalogVersion in 1L..version &&
                it.curriculumId in curriculumIds && it.subjectId in subjectIds &&
                it.rightsStatus in setOf("unknown", "link_only", "personal_use", "redistribution_allowed", "public_domain", "permission_required") &&
                (it.downloadUrl == null || (
                    it.downloadUrl.startsWith("https://") &&
                        it.rightsStatus in setOf("personal_use", "redistribution_allowed", "public_domain") &&
                        !it.rightsEvidenceUrl.isNullOrBlank() &&
                        !it.downloadVerifiedAt.isNullOrBlank() &&
                        !it.expectedSha256.isNullOrBlank() &&
                        (it.expectedSizeBytes ?: 0L) > 0L &&
                        it.format != "unknown"
                    )) &&
                (it.rightsEvidenceUrl == null || it.rightsEvidenceUrl.startsWith("https://"))
        }) { "Invalid book provenance, rights status, or download URL" }
    }

    private fun <T> JSONArray.toEntities(
        mapper: (JSONObject) -> T
    ): List<T> = (0 until length()).map { index -> mapper(getJSONObject(index)) }

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) null else getString(key)

    private fun JSONObject.nullableInt(key: String): Int? =
        if (isNull(key)) null else getInt(key)

    private fun JSONObject.nullableLong(key: String): Long? =
        if (isNull(key)) null else getLong(key)

    /**
     * Stable checksum serialization: object keys are sorted recursively while
     * array order is preserved. This keeps catalog hashes independent of the
     * JSONObject implementation's internal map ordering.
     */
    private fun canonicalJson(value: Any?): String = when {
        value == JSONObject.NULL -> "null"
        value is JSONObject -> value.keys().asSequence().toList().sorted().joinToString(
            separator = ",",
            prefix = "{",
            postfix = "}"
        ) { key -> JSONObject.quote(key) + ":" + canonicalJson(value.get(key)) }
        value is JSONArray -> (0 until value.length()).joinToString(
            separator = ",",
            prefix = "[",
            postfix = "]"
        ) { index -> canonicalJson(value.get(index)) }
        value is String -> JSONObject.quote(value)
        value is Number -> value.toString()
        value is Boolean -> value.toString()
        else -> error("Unsupported catalog JSON value")
    }

    private fun crc32(bytes: ByteArray): String {
        val crc = CRC32()
        crc.update(bytes)
        return "crc32:" + crc.value.toString(16).padStart(8, '0')
    }
}

data class CatalogInstallResult(
    val datasetVersion: Long,
    val institutionsAddedOrUpdated: Int,
    val curriculaAddedOrUpdated: Int,
    val alreadyInstalled: Boolean
)
