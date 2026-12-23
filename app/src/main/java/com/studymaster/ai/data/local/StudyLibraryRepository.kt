package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Student-scoped library reads require the active academic policy. Catalog
 * ingestion and maintenance writes remain institution-keyed and are not UI reads.
 */
class StudyLibraryRepository(private val dao: StudyRecordDao) {

    /**
     * Student-scoped library stream. Unknown or incomplete profiles return an
     * empty stream; records are filtered before reaching any UI consumer.
     */
    fun observeCoursesForStudent(profile: StudentStudyProfile): Flow<List<StudyRecord>> {
        val policy = StudentExperiencePolicy.resolve(profile)
        val institutionId = policy.contentScope.institutionId
        if (!policy.isConfigured || institutionId.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return observeCoursesForPolicy(policy)
    }

    fun searchForStudent(profile: StudentStudyProfile, query: String): Flow<List<StudyRecord>> {
        val policy = StudentExperiencePolicy.resolve(profile)
        val institutionId = policy.contentScope.institutionId
        if (!policy.isConfigured || institutionId.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return dao.searchInstitution(institutionId, query.trim()).map { records ->
            records.filter(policy::allows)
        }
    }

    fun observeSemester(policy: StudentExperiencePolicy): Flow<List<StudyRecord>> {
        val scope = policy.contentScope
        if (!policy.isConfigured || scope.level.isBlank() || scope.semester.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return dao.observeSemester(scope.institutionId, scope.level, scope.semester)
            .map { records -> records.filter(policy::allows) }
    }

    fun search(policy: StudentExperiencePolicy, query: String): Flow<List<StudyRecord>> {
        if (!policy.isConfigured || policy.contentScope.institutionId.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return dao.searchInstitution(policy.contentScope.institutionId, query.trim())
            .map { records -> records.filter(policy::allows) }
    }

    fun observeDownloaded(policy: StudentExperiencePolicy): Flow<List<StudyRecord>> {
        if (!policy.isConfigured || policy.contentScope.institutionId.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return dao.observeDownloaded(policy.contentScope.institutionId)
            .map { records -> records.filter(policy::allows) }
    }

    fun observeCount(policy: StudentExperiencePolicy): Flow<Int> =
        observeCoursesForPolicy(policy).map { it.size }

    private fun observeCoursesForPolicy(policy: StudentExperiencePolicy): Flow<List<StudyRecord>> {
        val institutionId = policy.contentScope.institutionId
        if (!policy.isConfigured || institutionId.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return dao.observeInstitutionRecords(institutionId).map { records ->
            records.filter(policy::allows)
        }
    }

    suspend fun saveInstitutionRecords(institutionId: String, records: List<StudyRecord>) {
        val stableId = institutionId.trim()
        require(stableId.isNotBlank()) { "institutionId is required" }
        require(records.all { it.institutionId == stableId }) {
            "A library batch cannot contain records from another institution"
        }
        require(records.all { it.courseCode.isNotBlank() && it.courseName.isNotBlank() }) {
            "Every course must have a code and a name"
        }
        dao.upsertAll(records)
    }

    suspend fun removeInstitutionLibrary(institutionId: String) {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        dao.deleteInstitutionRecords(institutionId.trim())
    }
}
