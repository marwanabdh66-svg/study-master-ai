package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyBookDao {
    @Query("DELETE FROM study_books WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("DELETE FROM study_books WHERE profileId = :profileId AND bookId LIKE 'book-%'")
    suspend fun deleteSyntheticBooks(profileId: String): Int

    @Query("SELECT * FROM study_books WHERE profileId = :profileId ORDER BY title COLLATE NOCASE")
    fun observeBooks(profileId: String): Flow<List<StudyBookEntity>>

    @Query("SELECT * FROM study_books WHERE profileId = :profileId AND bookId = :bookId LIMIT 1")
    suspend fun getBook(profileId: String, bookId: String): StudyBookEntity?

    @Upsert
    suspend fun upsert(book: StudyBookEntity)
}

@Dao
interface DownloadTaskDao {
    @Query("DELETE FROM download_tasks WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("SELECT * FROM download_tasks WHERE taskId = :taskId LIMIT 1")
    suspend fun getTask(taskId: String): DownloadTaskEntity?

    @Query("SELECT * FROM download_tasks WHERE profileId = :profileId AND bookId = :bookId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getTaskForProfileAndBook(profileId: String, bookId: String): DownloadTaskEntity?

    /**
     * Makes enqueue idempotent for a profile/book pair without changing the
     * persisted schema. The existing task (including its resume metadata) wins.
     */
    @Transaction
    suspend fun getOrInsertTask(task: DownloadTaskEntity): DownloadTaskEntity {
        val existing = getTaskForProfileAndBook(task.profileId, task.bookId)
        if (existing != null) return existing
        upsert(task)
        return task
    }

    @Query("SELECT * FROM download_tasks WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun observeTasks(profileId: String): Flow<List<DownloadTaskEntity>>

    @Query("SELECT * FROM download_tasks WHERE status IN ('queued', 'downloading', 'paused', 'failed') ORDER BY updatedAt ASC")
    suspend fun getRecoverableTasks(): List<DownloadTaskEntity>

    @Upsert
    suspend fun upsert(task: DownloadTaskEntity)

    @Query("UPDATE download_tasks SET downloadedBytes = :downloadedBytes, totalBytes = :totalBytes, etag = :etag, lastModified = :lastModified, status = :status, updatedAt = :updatedAt WHERE taskId = :taskId")
    suspend fun updateProgress(
        taskId: String,
        downloadedBytes: Long,
        totalBytes: Long?,
        etag: String?,
        lastModified: String?,
        status: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM download_tasks WHERE taskId = :taskId")
    suspend fun delete(taskId: String)
}

@Dao
interface ReaderProgressDao {
    @Query("DELETE FROM reader_progress WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("SELECT * FROM reader_progress WHERE profileId = :profileId AND bookId = :bookId LIMIT 1")
    suspend fun getProgress(profileId: String, bookId: String): ReaderProgressEntity?

    @Query("SELECT * FROM reader_progress WHERE profileId = :profileId AND bookId = :bookId LIMIT 1")
    fun observeProgress(profileId: String, bookId: String): Flow<ReaderProgressEntity?>

    @Upsert
    suspend fun save(progress: ReaderProgressEntity)
}

@Dao
interface BookNoteDao {
    @Query("DELETE FROM book_notes WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("SELECT * FROM book_notes WHERE profileId = :profileId AND bookId = :bookId ORDER BY pageIndex, createdAt")
    fun observeNotes(profileId: String, bookId: String): Flow<List<BookNoteEntity>>

    @Query("SELECT * FROM book_notes WHERE profileId = :profileId AND bookId = :bookId AND pageIndex = :pageIndex LIMIT 1")
    suspend fun getPageNote(profileId: String, bookId: String, pageIndex: Int): BookNoteEntity?

    @Query("SELECT * FROM book_notes WHERE noteId = :noteId AND profileId = :profileId AND bookId = :bookId LIMIT 1")
    suspend fun getNote(noteId: Long, profileId: String, bookId: String): BookNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: BookNoteEntity): Long

    @Query("UPDATE book_notes SET noteText = :text, updatedAt = :updatedAt WHERE noteId = :noteId AND profileId = :profileId AND bookId = :bookId")
    suspend fun updateNote(noteId: Long, profileId: String, bookId: String, text: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM book_notes WHERE profileId = :profileId AND bookId = :bookId AND pageIndex = :pageIndex")
    suspend fun deletePageNote(profileId: String, bookId: String, pageIndex: Int)

    @Query("DELETE FROM book_notes WHERE noteId = :noteId AND profileId = :profileId AND bookId = :bookId")
    suspend fun delete(noteId: Long, profileId: String, bookId: String)
}

@Dao
interface ReaderHighlightDao {
    @Query("DELETE FROM reader_highlights WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("SELECT * FROM reader_highlights WHERE profileId = :profileId AND bookId = :bookId ORDER BY createdAt DESC")
    fun observeHighlights(profileId: String, bookId: String): Flow<List<ReaderHighlightEntity>>

    @Insert
    suspend fun insert(highlight: ReaderHighlightEntity): Long

    @Query("UPDATE reader_highlights SET colorInt = :colorInt WHERE highlightId = :highlightId AND profileId = :profileId AND bookId = :bookId")
    suspend fun updateColor(highlightId: Long, profileId: String, bookId: String, colorInt: Int)

    @Query("DELETE FROM reader_highlights WHERE highlightId = :highlightId AND profileId = :profileId AND bookId = :bookId")
    suspend fun delete(highlightId: Long, profileId: String, bookId: String)
}

@Dao
interface PdfHighlightDao {
    @Query("DELETE FROM pdf_highlights WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("SELECT * FROM pdf_highlights WHERE profileId = :profileId AND bookId = :bookId ORDER BY pageIndex, createdAt")
    fun observeHighlights(profileId: String, bookId: String): Flow<List<PdfHighlightEntity>>

    @Insert
    suspend fun insert(highlight: PdfHighlightEntity): Long

    @Query("UPDATE pdf_highlights SET colorInt = :colorInt WHERE highlightId = :highlightId AND profileId = :profileId AND bookId = :bookId")
    suspend fun updateColor(highlightId: Long, profileId: String, bookId: String, colorInt: Int)

    @Query("DELETE FROM pdf_highlights WHERE highlightId = :highlightId AND profileId = :profileId AND bookId = :bookId")
    suspend fun delete(highlightId: Long, profileId: String, bookId: String)
}

@Dao
interface ReaderBookmarkDao {
    @Query("DELETE FROM reader_bookmarks WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: String): Int


    @Query("SELECT * FROM reader_bookmarks WHERE profileId = :profileId AND bookId = :bookId ORDER BY createdAt DESC")
    fun observeBookmarks(profileId: String, bookId: String): Flow<List<ReaderBookmarkEntity>>

    @Insert
    suspend fun insert(bookmark: ReaderBookmarkEntity): Long

    @Query("DELETE FROM reader_bookmarks WHERE bookmarkId = :bookmarkId AND profileId = :profileId AND bookId = :bookId")
    suspend fun delete(bookmarkId: Long, profileId: String, bookId: String)
}


@Dao
interface LessonModelAssetDao {
    @Query("SELECT * FROM lesson_model_assets WHERE profileId = :profileId AND bookId = :bookId ORDER BY pageIndex, lessonTitle")
    suspend fun getForBook(profileId: String, bookId: String): List<LessonModelAssetEntity>
    @Query("SELECT * FROM lesson_model_assets WHERE assetId = :assetId AND profileId = :profileId AND bookId = :bookId LIMIT 1")
    suspend fun getAsset(assetId: String, profileId: String, bookId: String): LessonModelAssetEntity?
    @Upsert suspend fun upsert(asset: LessonModelAssetEntity)
    @Upsert suspend fun upsertAll(assets: List<LessonModelAssetEntity>)
    @Query("UPDATE lesson_model_assets SET localRelativePath = :path, downloadState = 'verified', verifiedAt = :verifiedAt, updatedAt = :verifiedAt WHERE assetId = :assetId AND profileId = :profileId AND bookId = :bookId")
    suspend fun markVerified(assetId: String, profileId: String, bookId: String, path: String, verifiedAt: Long)
    @Query("UPDATE lesson_model_assets SET downloadState = 'pending', localRelativePath = NULL, verifiedAt = NULL, updatedAt = :updatedAt WHERE assetId = :assetId AND profileId = :profileId AND bookId = :bookId")
    suspend fun resetDownload(assetId: String, profileId: String, bookId: String, updatedAt: Long)
}
