package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.data.local.BookNoteEntity
import com.studymaster.ai.data.local.PdfHighlightEntity
import com.studymaster.ai.data.local.ReaderProgressEntity
import com.studymaster.ai.data.local.ReaderBookmarkEntity
import com.studymaster.ai.data.local.ReaderHighlightEntity
import com.studymaster.ai.data.local.StudyDatabase
import org.readium.r2.shared.publication.Locator
import kotlinx.coroutines.flow.Flow

/** Profile-scoped reading position, notes and annotations. */
class ReaderRepository(context: Context) {
    private val database = StudyDatabase.getInstance(context.applicationContext)

    fun observeProgress(profileId: String, bookId: String): Flow<ReaderProgressEntity?> =
        database.readerProgressDao().observeProgress(profileId, bookId)

    fun observeNotes(profileId: String, bookId: String): Flow<List<BookNoteEntity>> =
        database.bookNoteDao().observeNotes(profileId, bookId)

    fun observeBookmarks(profileId: String, bookId: String): Flow<List<ReaderBookmarkEntity>> =
        database.readerBookmarkDao().observeBookmarks(profileId, bookId)

    suspend fun saveBookmark(profileId: String, bookId: String, locator: Locator): Long {
        val label = locator.title?.takeIf { it.isNotBlank() }
            ?: locator.text?.highlight?.takeIf { it.isNotBlank() }
            ?: locator.href.toString()
        return database.readerBookmarkDao().insert(
            ReaderBookmarkEntity(
                profileId = profileId,
                bookId = bookId,
                locatorJson = locator.toJSON().toString(),
                label = label
            )
        )
    }

    suspend fun deleteBookmark(bookmarkId: Long, profileId: String, bookId: String) {
        database.readerBookmarkDao().delete(bookmarkId, profileId, bookId)
    }

    fun observeHighlights(profileId: String, bookId: String): Flow<List<ReaderHighlightEntity>> =
        database.readerHighlightDao().observeHighlights(profileId, bookId)

    suspend fun saveHighlight(
        profileId: String,
        bookId: String,
        locator: Locator,
        selectedText: String,
        colorInt: Int
    ): Long {
        require(profileId.isNotBlank() && bookId.isNotBlank())
        require(selectedText.isNotBlank())
        return database.readerHighlightDao().insert(
            ReaderHighlightEntity(
                profileId = profileId,
                bookId = bookId,
                locatorJson = locator.toJSON().toString(),
                selectedText = selectedText.trim(),
                colorInt = colorInt
            )
        )
    }

    suspend fun updateHighlightColor(highlightId: Long, profileId: String, bookId: String, colorInt: Int) {
        database.readerHighlightDao().updateColor(highlightId, profileId, bookId, colorInt)
    }

    suspend fun deleteHighlight(highlightId: Long, profileId: String, bookId: String) {
        database.readerHighlightDao().delete(highlightId, profileId, bookId)
    }

    fun observePdfHighlights(profileId: String, bookId: String): Flow<List<PdfHighlightEntity>> =
        database.pdfHighlightDao().observeHighlights(profileId, bookId)

    /**
     * rectsJson must contain page-relative normalized rectangles (0..1), not screen pixels.
     * A single selection may produce multiple rectangles when text wraps across lines.
     */
    suspend fun savePdfHighlight(
        profileId: String,
        bookId: String,
        pageIndex: Int,
        selectedText: String,
        rectsJson: String,
        colorInt: Int
    ): Long {
        require(profileId.isNotBlank() && bookId.isNotBlank())
        require(pageIndex >= 0)
        require(selectedText.isNotBlank())
        require(rectsJson.isNotBlank())
        return database.pdfHighlightDao().insert(
            PdfHighlightEntity(
                profileId = profileId,
                bookId = bookId,
                pageIndex = pageIndex,
                selectedText = selectedText.trim(),
                rectsJson = rectsJson,
                colorInt = colorInt
            )
        )
    }

    suspend fun updatePdfHighlightColor(
        highlightId: Long,
        profileId: String,
        bookId: String,
        colorInt: Int
    ) {
        database.pdfHighlightDao().updateColor(highlightId, profileId, bookId, colorInt)
    }

    suspend fun deletePdfHighlight(highlightId: Long, profileId: String, bookId: String) {
        database.pdfHighlightDao().delete(highlightId, profileId, bookId)
    }

    suspend fun getProgress(profileId: String, bookId: String): ReaderProgressEntity? =
        database.readerProgressDao().getProgress(profileId, bookId)

    suspend fun getPageNote(profileId: String, bookId: String, pageIndex: Int): String =
        database.bookNoteDao().getPageNote(profileId, bookId, pageIndex)?.noteText.orEmpty()

    suspend fun saveLocatorNote(profileId: String, bookId: String, locator: Locator, text: String): Long {
        require(profileId.isNotBlank() && bookId.isNotBlank())
        require(text.isNotBlank())
        val position = locator.locations.position ?: 0
        return database.bookNoteDao().insert(
            BookNoteEntity(
                profileId = profileId,
                bookId = bookId,
                pageIndex = position,
                noteText = text.trim(),
                locatorJson = locator.toJSON().toString()
            )
        )
    }

    suspend fun updateNote(noteId: Long, profileId: String, bookId: String, text: String) {
        require(text.isNotBlank())
        database.bookNoteDao().updateNote(noteId, profileId, bookId, text.trim())
    }

    suspend fun deleteNote(noteId: Long, profileId: String, bookId: String) {
        database.bookNoteDao().delete(noteId, profileId, bookId)
    }

    suspend fun saveLocator(profileId: String, bookId: String, locator: Locator) {
        val now = System.currentTimeMillis()
        val dao = database.readerProgressDao()
        val existing = dao.getProgress(profileId, bookId)
        val progression = locator.locations.totalProgression
            ?: locator.locations.progression
            ?: existing?.progressPercent?.toDouble()
            ?: 0.0

        dao.save(
            ReaderProgressEntity(
                progressId = existing?.progressId ?: "$profileId:$bookId",
                profileId = profileId,
                bookId = bookId,
                pageIndex = locator.locations.position ?: existing?.pageIndex ?: 1,
                locatorJson = locator.toJSON().toString(),
                progressPercent = (progression * 100.0).toFloat().coerceIn(0f, 100f),
                lastOpenedAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun savePage(profileId: String, bookId: String, pageIndex: Int) {
        val now = System.currentTimeMillis()
        database.readerProgressDao().save(
            ReaderProgressEntity(
                progressId = "$profileId:$bookId",
                profileId = profileId,
                bookId = bookId,
                pageIndex = pageIndex.coerceAtLeast(1),
                progressPercent = 0f,
                lastOpenedAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun saveNote(profileId: String, bookId: String, pageIndex: Int, text: String) {
        val dao = database.bookNoteDao()
        if (text.isBlank()) {
            dao.deletePageNote(profileId, bookId, pageIndex)
            return
        }
        val existing = dao.getPageNote(profileId, bookId, pageIndex)
        dao.insert(
            BookNoteEntity(
                noteId = existing?.noteId ?: 0L,
                profileId = profileId,
                bookId = bookId,
                pageIndex = pageIndex,
                noteText = text,
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
