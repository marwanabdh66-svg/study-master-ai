package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.Book
import com.studymaster.ai.data.local.StudyBookEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Profile-scoped view of the verified curriculum catalog.
 * Only school curriculum metadata is synchronized into a student's book list.
 */
class StudyBookRepository(context: Context) {
    private val database = StudyDatabase.getInstance(context.applicationContext)
    private val dao = database.studyBookDao()

    fun observeBooks(profileId: String): Flow<List<Book>> {
        val subjectNames = database.studentProfileDao().observeProfile(profileId).flatMapLatest { profile ->
            if (profile == null) flowOf(emptyMap())
            else database.educationCatalogDao().observeSubjects(profile.curriculumId).map { subjects ->
                subjects.associate { it.subjectId to it.nameAr }
            }
        }
        return combine(dao.observeBooks(profileId), subjectNames) { rows, names ->
            rows.map { row ->
                Book(
                    title = row.title,
                    subject = names[row.subjectId] ?: row.subjectId,
                    grade = row.stage,
                    downloaded = row.isAvailableOffline,
                    core = row.isCore,
                    modelAssetPath = row.modelAssetPath,
                    bookId = row.bookId,
                    localFilePath = row.localFilePath
                )
            }
        }
    }

    /**
     * Syncs only books belonging to the selected basic/secondary curriculum.
     * Existing verified local-file state is preserved for matching book IDs.
     * Old generated demo IDs are removed; university profiles are never synced.
     */
    suspend fun syncSchoolCurriculum(profileId: String) {
        require(profileId.isNotBlank())
        val profile = requireNotNull(database.studentProfileDao().getProfile(profileId)) {
            "Student profile does not exist"
        }
        require(com.studymaster.ai.SchoolEducationPolicy.isSchoolStage(profile.educationStage)) {
            "Only basic and secondary school profiles can access the student book catalog"
        }

        val catalogBooks = database.educationCatalogDao()
            .observeCatalogBooks(profile.curriculumId, null)
            .first()

        dao.deleteSyntheticBooks(profileId)
        catalogBooks.forEach { catalogBook ->
            val existing = dao.getBook(profileId, catalogBook.bookId)
            dao.upsert(
                StudyBookEntity(
                    profileId = profileId,
                    bookId = catalogBook.bookId,
                    curriculumId = profile.curriculumId,
                    subjectId = catalogBook.subjectId,
                    title = catalogBook.title,
                    stage = catalogBook.gradeLevel,
                    format = catalogBook.format,
                    localFilePath = existing?.localFilePath,
                    modelAssetPath = existing?.modelAssetPath,
                    isAvailableOffline = existing?.isAvailableOffline ?: false,
                    isCore = existing?.isCore ?: true
                )
            )
        }
    }
}
