package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Institution-isolated library access. Every public read/write requires the
 * stable institution ID so records from different universities cannot mix.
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
        return dao.observeInstitutionRecords(institutionId).map { records ->
            records.filter(policy::allows)
        }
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

    fun observeCourses(institutionId: String): Flow<List<StudyRecord>> {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        return dao.observeInstitutionRecords(institutionId.trim())
    }

    fun observeSemester(institutionId: String, level: String, semester: String): Flow<List<StudyRecord>> {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        require(level.isNotBlank() && semester.isNotBlank()) { "level and semester are required" }
        return dao.observeSemester(institutionId.trim(), level.trim(), semester.trim())
    }

    fun search(institutionId: String, query: String): Flow<List<StudyRecord>> {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        return dao.searchInstitution(institutionId.trim(), query.trim())
    }

    fun observeDownloaded(institutionId: String): Flow<List<StudyRecord>> {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        return dao.observeDownloaded(institutionId.trim())
    }

    fun observeCount(institutionId: String): Flow<Int> {
        require(institutionId.isNotBlank()) { "institutionId is required" }
        return dao.observeInstitutionCount(institutionId.trim())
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
