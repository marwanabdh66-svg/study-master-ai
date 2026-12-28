package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Student-scoped library reads require the active academic policy. Catalog
 * ingestion and maintenance writes remain institution-keyed and are not UI reads.
 */
class StudyLibraryRepository(private val dao: StudyRecordDao) {

    fun observeCoursesForStudent(profile: StudentStudyProfile): Flow<List<StudyRecord>> =
        observeCoursesForPolicy(StudentExperiencePolicy.resolve(profile))

    fun searchForStudent(profile: StudentStudyProfile, query: String): Flow<List<StudyRecord>> =
        search(StudentExperiencePolicy.resolve(profile), query)

    fun observeSemester(policy: StudentExperiencePolicy): Flow<List<StudyRecord>> =
        observeCoursesForPolicy(policy)

    fun search(policy: StudentExperiencePolicy, query: String): Flow<List<StudyRecord>> {
        val scope = queryScope(policy) ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return dao.observeStudentScope(
            scope.institutionId,
            scope.level,
            scope.semester,
            scope.college,
            scope.department,
            scope.program,
            scope.academicYear
        ).map { records ->
            records.filter { policy.allows(it) && StudyLibrarySearch.matches(it, query) }
        }
    }

    fun observeDownloaded(policy: StudentExperiencePolicy): Flow<List<StudyRecord>> {
        val scope = queryScope(policy) ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return dao.observeDownloadedStudentScope(
            scope.institutionId,
            scope.level,
            scope.semester,
            scope.college,
            scope.department,
            scope.program,
            scope.academicYear,
            policy.studentScopeId
        ).map { records -> records.filter(policy::allows) }
    }

    fun observeCount(policy: StudentExperiencePolicy): Flow<Int> =
        observeCoursesForPolicy(policy).map { it.size }

    private fun observeCoursesForPolicy(policy: StudentExperiencePolicy): Flow<List<StudyRecord>> {
        val scope = queryScope(policy) ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return dao.observeStudentScope(
            scope.institutionId,
            scope.level,
            scope.semester,
            scope.college,
            scope.department,
            scope.program,
            scope.academicYear
        ).map { records -> records.filter(policy::allows) }
    }

    private fun queryScope(policy: StudentExperiencePolicy): LibraryQueryScope? {
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId)) return null
        val academic = policy.contentScope
        val level: String
        val semester: String
        val college: String
        val department: String
        val program: String
        when (policy.kind) {
            StudentEducationKind.SCHOOL -> {
                level = academic.grade
                semester = ""
                college = ""
                department = ""
                program = academic.schoolSystem
            }
            StudentEducationKind.UNIVERSITY -> {
                level = academic.level
                semester = academic.semester
                college = academic.college
                department = academic.department
                program = academic.program
            }
            StudentEducationKind.INSTITUTE -> {
                level = academic.level
                semester = ""
                college = ""
                department = ""
                program = academic.program
            }
            StudentEducationKind.UNSET -> return null
        }
        if (academic.institutionId.isBlank() || level.isBlank() || program.isBlank()) return null
        return LibraryQueryScope(
            institutionId = academic.institutionId,
            level = level,
            semester = semester,
            college = college,
            department = department,
            program = program,
            academicYear = academic.academicYear
        )
    }

    private data class LibraryQueryScope(
        val institutionId: String,
        val level: String,
        val semester: String,
        val college: String,
        val department: String,
        val program: String,
        val academicYear: String
    )

    suspend fun saveInstitutionRecords(institutionId: String, records: List<StudyRecord>) {
        val stableId = institutionId.trim()
        require(stableId.isNotBlank()) { "institutionId is required" }
        require(records.all { it.institutionId == stableId }) {
            "A library batch cannot contain records from another institution"
        }
        require(records.all { it.courseCode.isNotBlank() && it.courseName.isNotBlank() }) {
            "Every course must have a code and a name"
        }
        require(records.all { it.levelName.isNotBlank() && it.programName?.isNotBlank() == true }) {
            "Every resource must have a complete academic scope"
        }
        require(records.all {
            ResourceDownloadUrlPolicy.isAllowed(it.sourceUrl) &&
                it.sourcePublisher?.isNotBlank() == true && it.edition?.isNotBlank() == true
        }) {
            "Every indexed resource must include a valid HTTPS source, publisher and edition"
        }
        val duplicateKeys = records.groupBy {
            listOf(
                it.collegeName.orEmpty().trim(),
                it.departmentName.orEmpty().trim(),
                it.programName.orEmpty().trim(),
                it.courseCode.trim(),
                it.academicYear.trim(),
                it.levelName.trim(),
                it.semesterName.trim()
            ).joinToString("|")
        }
        require(duplicateKeys.values.none { it.size > 1 }) {
            "A resource batch cannot contain duplicate course edition and semester keys"
        }
        require(records.all {
            it.verificationStatus in setOf("NEEDS_VERIFICATION", "UNVERIFIED", "SOURCE_CHECKED", "OFFICIALLY_VERIFIED", "OUTDATED", "REJECTED") &&
                it.usageRights in setOf("UNKNOWN", "RESTRICTED", "PUBLIC_DOMAIN", "OPEN_LICENSE", "PERMISSION_GRANTED")
        }) {
            "Every resource must use a supported verification status and usage-rights value"
        }

        require(records.all { record ->
            val manifestUrl = record.interactiveManifestUrl
            val manifestDigest = record.interactiveManifestSha256
            (manifestUrl == null && manifestDigest == null) ||
                (manifestUrl != null && manifestDigest != null &&
                    ResourceDownloadUrlPolicy.isAllowed(manifestUrl) &&
                    manifestDigest.matches(Regex("[A-Fa-f0-9]{64}")))
        }) {
            "Interactive manifests require an allowed HTTPS URL and a trusted SHA-256 digest"
        }
        dao.upsertAll(records.map { record ->
            record.copy(
                collegeName = record.collegeName?.trim().orEmpty(),
                departmentName = record.departmentName?.trim().orEmpty(),
                programName = record.programName?.trim()
            )
        })
    }

    suspend fun attachDownload(record: StudyRecord, policy: StudentExperiencePolicy, downloadId: Long) {
        require(downloadId > 0L && policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId) && policy.allows(record)) {
            "download does not belong to the active student scope"
        }
        require(ResourceDownloadUrlPolicy.canDownload(record)) {
            "download provenance and usage rights are not approved"
        }
        val changed = dao.setDownloadId(record.id, record.institutionId, policy.studentScopeId, downloadId)
        require(changed == 1) { "resource download record could not be saved" }
    }

    suspend fun markDownloaded(record: StudyRecord, policy: StudentExperiencePolicy, downloaded: Boolean) {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId) && policy.allows(record)) {
            "resource is outside the active student scope"
        }
        val changed = dao.setDownloaded(record.id, record.institutionId, policy.studentScopeId, downloaded)
        require(changed == 1) { "resource download state could not be saved" }
    }

    suspend fun removeInstitutionLibrary(institutionId: String) {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        dao.deleteInstitutionRecords(institutionId.trim())
    }
}
