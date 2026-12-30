package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.Book
import com.studymaster.ai.data.local.StudyBookEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Profile-scoped catalog repository. It only seeds catalog metadata;
 * it never marks a book offline until a verified file has been downloaded.
 */
class StudyBookRepository(context: Context) {
    private val database = StudyDatabase.getInstance(context.applicationContext)
    private val dao = database.studyBookDao()

    fun observeBooks(profileId: String): Flow<List<Book>> =
        dao.observeBooks(profileId).map { rows ->
            rows.map { row ->
                Book(
                    title = row.title,
                    subject = row.subjectId,
                    grade = row.stage,
                    downloaded = row.isAvailableOffline,
                    core = row.isCore,
                    modelAssetPath = row.modelAssetPath,
                    bookId = row.bookId,
                    localFilePath = row.localFilePath
                )
            }
        }

    suspend fun seedDefaultCatalog(profileId: String, defaults: List<Book>) {
        require(profileId.isNotBlank())
        val profile = requireNotNull(database.studentProfileDao().getProfile(profileId)) {
            "Student profile does not exist"
        }
        defaults.forEach { book ->
            if (dao.getBook(profileId, book.bookId) == null) {
                dao.upsert(
                    StudyBookEntity(
                        profileId = profileId,
                        bookId = book.bookId,
                        curriculumId = profile.curriculumId,
                        subjectId = book.subject,
                        title = book.title,
                        stage = book.grade,
                        format = "unknown",
                        isAvailableOffline = false,
                        isCore = book.core
                    )
                )
            }
        }
    }
}
