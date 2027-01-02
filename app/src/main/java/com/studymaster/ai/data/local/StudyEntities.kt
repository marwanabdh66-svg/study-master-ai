package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "study_books", primaryKeys = ["profileId", "bookId"], indices = [Index("profileId"), Index("curriculumId"), Index("subjectId")])
data class StudyBookEntity(
    val profileId: String,
    val bookId: String,
    val curriculumId: String,
    val subjectId: String,
    val title: String,
    val stage: String,
    val format: String,
    val localFilePath: String? = null,
    val modelAssetPath: String? = null,
    val isAvailableOffline: Boolean = false,
    @ColumnInfo(defaultValue = "1") val isCore: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "download_tasks", indices = [Index("profileId"), Index("bookId"), Index("status")])
data class DownloadTaskEntity(
    @PrimaryKey val taskId: String,
    val profileId: String,
    val bookId: String,
    val sourceUrl: String,
    val destinationPath: String,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long? = null,
    val etag: String? = null,
    val lastModified: String? = null,
    val status: String = "queued",
    val retryCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reader_progress")
data class ReaderProgressEntity(
    @PrimaryKey val progressId: String,
    val profileId: String,
    val bookId: String,
    val pageIndex: Int = 0,
    val locatorJson: String? = null,
    val progressPercent: Float = 0f,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "book_notes", indices = [Index("profileId"), Index("bookId"), Index("pageIndex")])
data class BookNoteEntity(
    @PrimaryKey(autoGenerate = true) val noteId: Long = 0L,
    val profileId: String,
    val bookId: String,
    val pageIndex: Int,
    val noteText: String,
    val locatorJson: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reader_highlights", indices = [Index("profileId"), Index("bookId")])
data class ReaderHighlightEntity(
    @PrimaryKey(autoGenerate = true) val highlightId: Long = 0L,
    val profileId: String,
    val bookId: String,
    val locatorJson: String,
    val selectedText: String,
    val colorInt: Int,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * PDF annotations use page-relative normalized rectangles encoded as JSON.
 * Keeping geometry separate from EPUB locators avoids changing existing EPUB highlights.
 */
@Entity(
    tableName = "pdf_highlights",
    indices = [Index("profileId"), Index("bookId"), Index("pageIndex")]
)
data class PdfHighlightEntity(
    @PrimaryKey(autoGenerate = true) val highlightId: Long = 0L,
    val profileId: String,
    val bookId: String,
    val pageIndex: Int,
    val selectedText: String,
    val rectsJson: String,
    val colorInt: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reader_bookmarks", indices = [Index("profileId"), Index("bookId")])
data class ReaderBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val bookmarkId: Long = 0L,
    val profileId: String,
    val bookId: String,
    val locatorJson: String,
    val label: String,
    val createdAt: Long = System.currentTimeMillis()
)


/** Verified 3D lesson asset provenance and profile-scoped offline state. */
@Entity(tableName = "lesson_model_assets", indices = [Index("profileId", "bookId"), Index("bookId", "pageIndex")])
data class LessonModelAssetEntity(
    @PrimaryKey val assetId: String,
    val profileId: String,
    val bookId: String,
    val lessonId: String,
    val lessonTitle: String,
    val pageIndex: Int?,
    val locatorHref: String?,
    val sourceUrl: String,
    val expectedSizeBytes: Long,
    val expectedSha256: String,
    val mimeType: String,
    val rightsStatus: String,
    val rightsEvidenceUrl: String,
    @ColumnInfo(defaultValue = "''") val attributionText: String,
    val localRelativePath: String?,
    val downloadState: String,
    val verifiedAt: Long?,
    val updatedAt: Long
)
