package com.studymaster.ai.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.studymaster.ai.data.local.CatalogBookEntity
import com.studymaster.ai.data.local.CatalogStateEntity
import com.studymaster.ai.data.local.ContentSourceEntity
import com.studymaster.ai.data.local.CurriculumSubjectEntity
import com.studymaster.ai.data.local.EducationCurriculumEntity
import com.studymaster.ai.data.local.EducationSubjectEntity
import com.studymaster.ai.data.local.EducationalInstitutionEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow

/** Local-first directory, curriculum, book and source-provenance repository. */
class EducationCatalogRepository(context: Context) {
    private val database = StudyDatabase.getInstance(context.applicationContext)
    private val dao = database.educationCatalogDao()

    fun observeInstitutions(countryCode: String = "YE"): Flow<List<EducationalInstitutionEntity>> =
        dao.observeInstitutions(countryCode)

    fun observeInstitutionsByGovernorate(governorate: String, countryCode: String = "YE"): Flow<List<EducationalInstitutionEntity>> =
        dao.observeInstitutionsByGovernorate(countryCode, governorate)

    fun observeCurricula(institutionId: String? = null, educationStage: String? = null, gradeLevel: String? = null, countryCode: String = "YE"): Flow<List<EducationCurriculumEntity>> =
        dao.observeCurricula(countryCode, institutionId, educationStage, gradeLevel)

    fun observeSubjects(curriculumId: String): Flow<List<EducationSubjectEntity>> = dao.observeSubjects(curriculumId)

    fun observeBooks(curriculumId: String, subjectId: String? = null): Flow<List<CatalogBookEntity>> =
        dao.observeCatalogBooks(curriculumId, subjectId)

    fun observeBooksBySource(sourceId: String): Flow<List<CatalogBookEntity>> = dao.observeBooksBySource(sourceId)

    fun observeContentSources(countryCode: String = "YE"): Flow<List<ContentSourceEntity>> =
        dao.observeContentSources(countryCode)

    suspend fun getContentSource(sourceId: String): ContentSourceEntity? = dao.getContentSource(sourceId)

    suspend fun installContentSources(sources: List<ContentSourceEntity>) {
        require(sources.map { it.sourceId }.distinct().size == sources.size)
        require(sources.all { it.countryCode == "YE" && it.canonicalUrl.startsWith("https://") })
        database.withTransaction { dao.upsertContentSources(sources) }
    }

    suspend fun getInstitution(institutionId: String): EducationalInstitutionEntity? = dao.getInstitution(institutionId)
    suspend fun getCurriculum(curriculumId: String): EducationCurriculumEntity? = dao.getCurriculum(curriculumId)
    suspend fun getInstalledVersion(catalogId: String): CatalogStateEntity? = dao.getCatalogState(catalogId)

    suspend fun installValidatedRelease(
        institutions: List<EducationalInstitutionEntity>,
        curricula: List<EducationCurriculumEntity>,
        subjects: List<EducationSubjectEntity>,
        curriculumSubjects: List<CurriculumSubjectEntity>,
        books: List<CatalogBookEntity>,
        state: CatalogStateEntity
    ) {
        require(state.catalogId.isNotBlank() && state.datasetVersion > 0L)
        require(institutions.all { it.catalogVersion in 1L..state.datasetVersion })
        require(curricula.all { it.catalogVersion in 1L..state.datasetVersion })
        require(subjects.all { it.catalogVersion in 1L..state.datasetVersion })
        require(curriculumSubjects.all { it.catalogVersion in 1L..state.datasetVersion })
        require(books.all { it.catalogVersion in 1L..state.datasetVersion })
        database.withTransaction {
            val current = dao.getCatalogState(state.catalogId)
            require(current == null || state.datasetVersion >= current.datasetVersion) {
                "Catalog release is older than the installed version"
            }
            dao.installCatalogMetadata(institutions, curricula, subjects, curriculumSubjects, books, state)
        }
    }
}
