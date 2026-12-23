package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookReadingProgressDao {
    @Query("SELECT * FROM book_reading_progress WHERE studentScopeId = :studentScopeId AND bookId = :bookId LIMIT 1")
    fun observe(studentScopeId: String, bookId: String): Flow<BookReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: BookReadingProgressEntity)

    @Query("DELETE FROM book_reading_progress WHERE studentScopeId = :studentScopeId AND bookId = :bookId")
    suspend fun delete(studentScopeId: String, bookId: String): Int

    @Query("DELETE FROM book_reading_progress WHERE studentScopeId = :studentScopeId")
    suspend fun deleteStudentScope(studentScopeId: String): Int
}

class BookReadingProgressRepository(private val dao: BookReadingProgressDao) {
    fun observe(studentScopeId: String, bookId: String): Flow<BookReadingProgressEntity?> =
        if (studentScopeId.isBlank() || bookId.isBlank()) kotlinx.coroutines.flow.flowOf(null)
        else dao.observe(studentScopeId.trim(), bookId.trim())

    suspend fun save(progress: BookReadingProgressEntity) {
        require(progress.isValid()) { "invalid book reading progress" }
        dao.upsert(progress.copy(studentScopeId = progress.studentScopeId.trim(), bookId = progress.bookId.trim()))
    }

    suspend fun delete(studentScopeId: String, bookId: String): Int {
        if (studentScopeId.isBlank() || bookId.isBlank()) return 0
        return dao.delete(studentScopeId.trim(), bookId.trim())
    }
}
