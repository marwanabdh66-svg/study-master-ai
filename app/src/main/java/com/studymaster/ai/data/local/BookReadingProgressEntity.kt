package com.studymaster.ai.data.local

import androidx.room.Entity

@Entity(
    tableName = "book_reading_progress",
    primaryKeys = ["studentScopeId", "bookId"]
)
data class BookReadingProgressEntity(
    val studentScopeId: String,
    val bookId: String,
    val currentPageIndex: Int,
    val zoom: Float,
    val updatedAtEpochMillis: Long
) {
    fun isValid(): Boolean =
        studentScopeId.isNotBlank() && studentScopeId.length <= 2_048 &&
            bookId.isNotBlank() && bookId.length <= 160 &&
            currentPageIndex in 0..100_000 &&
            zoom.isFinite() && zoom in 1f..3f &&
            updatedAtEpochMillis >= 0L
}
