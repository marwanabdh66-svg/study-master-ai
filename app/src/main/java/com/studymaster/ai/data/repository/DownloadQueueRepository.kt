package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.SchoolEducationPolicy
import com.studymaster.ai.data.download.BookDownloadManager
import com.studymaster.ai.data.local.DownloadTaskEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Profile-scoped facade for the persisted student download queue. */
class DownloadQueueRepository(context: Context) {
    private val appContext = context.applicationContext
    private val database = StudyDatabase.getInstance(appContext)
    private val dao = database.downloadTaskDao()
    private val manager = BookDownloadManager(appContext)

    fun observe(profileId: String): Flow<List<DownloadTaskEntity>> =
        dao.observeTasks(profileId)

    /**
     * Queues only verified downloadable books from the student's exact,
     * locked school curriculum and grade. Link-only catalog entries are skipped.
     */
    suspend fun enqueueVerifiedCurriculumBooks(
        profileId: String,
        curriculumId: String
    ): Int {
        require(profileId.isNotBlank() && curriculumId.isNotBlank())
        val profile = database.studentProfileDao().getProfile(profileId) ?: return 0
        if (!profile.isLocked || profile.curriculumId != curriculumId ||
            !SchoolEducationPolicy.isSchoolStage(profile.educationStage)
        ) return 0

        val books = database.educationCatalogDao()
            .observeCatalogBooks(curriculumId, null)
            .first()

        val allowedRights = setOf("personal_use", "redistribution_allowed", "public_domain")
        val allowedFormats = setOf("pdf", "epub")
        val allowedMimeTypes = setOf("application/pdf", "application/epub+zip")

        var queuedCount = 0
        books.asSequence()
            .filter { book ->
                book.curriculumId == profile.curriculumId &&
                    book.educationStage == profile.educationStage &&
                    book.gradeLevel == profile.gradeLevel &&
                    !book.sourceId.isNullOrBlank() &&
                    book.downloadUrl?.startsWith("https://", ignoreCase = true) == true &&
                    book.downloadFileName?.isNotBlank() == true &&
                    book.downloadMimeType?.lowercase()?.let { it in allowedMimeTypes } == true &&
                    book.format.lowercase() in allowedFormats &&
                    book.downloadVerifiedAt?.matches(Regex("^\\d{4}-\\d{2}-\\d{2}.*$")) == true &&
                    book.expectedSha256?.matches(Regex("(?i)^[0-9a-f]{64}$")) == true &&
                    (book.expectedSizeBytes ?: 0L) > 0L &&
                    book.rightsStatus in allowedRights &&
                    book.rightsEvidenceUrl?.startsWith("https://", ignoreCase = true) == true
            }
            .forEach { book ->
                manager.enqueue(
                    profileId = profileId,
                    bookId = book.bookId,
                    sourceUrl = requireNotNull(book.downloadUrl),
                    fileName = book.downloadFileName ?: "${book.bookId}.${book.format}"
                )
                queuedCount++
            }
        return queuedCount
    }

    suspend fun pause(taskId: String) = manager.pause(taskId)

    fun resume(taskId: String) = manager.resume(taskId)

    suspend fun cancel(taskId: String, deletePartialFile: Boolean = false) =
        manager.cancel(taskId, deletePartialFile)
}
