package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface EducationCatalogDao {
    @Query("SELECT * FROM educational_institutions WHERE countryCode = :countryCode AND isActive = 1 ORDER BY governorate, normalizedName")
    fun observeInstitutions(countryCode: String = "YE"): Flow<List<EducationalInstitutionEntity>>

    @Query("SELECT * FROM educational_institutions WHERE countryCode = :countryCode AND governorate = :governorate AND isActive = 1 ORDER BY normalizedName")
    fun observeInstitutionsByGovernorate(countryCode: String = "YE", governorate: String): Flow<List<EducationalInstitutionEntity>>

    @Query("SELECT * FROM educational_institutions WHERE institutionId = :institutionId LIMIT 1")
    suspend fun getInstitution(institutionId: String): EducationalInstitutionEntity?

    @Query("""
        SELECT * FROM education_curricula
        WHERE countryCode = :countryCode AND isActive = 1
          AND (:institutionId IS NULL OR institutionId = :institutionId OR institutionId IS NULL)
          AND (:educationStage IS NULL OR educationStage = :educationStage)
          AND (:gradeLevel IS NULL OR gradeLevel = :gradeLevel)
        ORDER BY name
    """)
    fun observeCurricula(countryCode: String = "YE", institutionId: String?, educationStage: String?, gradeLevel: String?): Flow<List<EducationCurriculumEntity>>

    @Query("SELECT * FROM education_curricula WHERE curriculumId = :curriculumId LIMIT 1")
    suspend fun getCurriculum(curriculumId: String): EducationCurriculumEntity?

    @Query("""
        SELECT s.* FROM education_subjects AS s
        INNER JOIN curriculum_subjects AS cs ON cs.subjectId = s.subjectId
        WHERE cs.curriculumId = :curriculumId
        ORDER BY cs.sortOrder, s.nameAr
    """)
    fun observeSubjects(curriculumId: String): Flow<List<EducationSubjectEntity>>

    @Query("SELECT * FROM catalog_books WHERE curriculumId = :curriculumId AND (:subjectId IS NULL OR subjectId = :subjectId) ORDER BY title")
    fun observeCatalogBooks(curriculumId: String, subjectId: String?): Flow<List<CatalogBookEntity>>

    @Query("SELECT * FROM catalog_books WHERE bookId = :bookId LIMIT 1")
    suspend fun getCatalogBook(bookId: String): CatalogBookEntity?

    @Query("SELECT * FROM catalog_books WHERE sourceId = :sourceId ORDER BY title")
    fun observeBooksBySource(sourceId: String): Flow<List<CatalogBookEntity>>

    @Query("SELECT * FROM content_sources WHERE isActive = 1 AND countryCode = :countryCode ORDER BY sourceType, title")
    fun observeContentSources(countryCode: String = "YE"): Flow<List<ContentSourceEntity>>

    @Query("SELECT * FROM content_sources WHERE sourceId = :sourceId LIMIT 1")
    suspend fun getContentSource(sourceId: String): ContentSourceEntity?

    @Query("SELECT * FROM catalog_state WHERE catalogId = :catalogId LIMIT 1")
    suspend fun getCatalogState(catalogId: String): CatalogStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstitutions(items: List<EducationalInstitutionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCurricula(items: List<EducationCurriculumEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjects(items: List<EducationSubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCurriculumSubjects(items: List<CurriculumSubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooks(items: List<CatalogBookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContentSources(items: List<ContentSourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCatalogState(state: CatalogStateEntity)

    @Transaction
    suspend fun installCatalogMetadata(
        institutions: List<EducationalInstitutionEntity>,
        curricula: List<EducationCurriculumEntity>,
        subjects: List<EducationSubjectEntity>,
        curriculumSubjects: List<CurriculumSubjectEntity>,
        books: List<CatalogBookEntity>,
        state: CatalogStateEntity
    ) {
        upsertInstitutions(institutions)
        upsertCurricula(curricula)
        upsertSubjects(subjects)
        upsertCurriculumSubjects(curriculumSubjects)
        upsertBooks(books)
        saveCatalogState(state)
    }
}
