package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BookReadingProgressDao {
    @Query("SELECT * FROM book_reading_progress WHERE studentScopeId = :studentScopeId AND bookId = :bookId LIMIT 1")
    fun observe(studentScopeId: String, bookId: String): Flow<BookReadingProgressEntity?>

    @Query("SELECT * FROM book_reading_progress WHERE studentScopeId = :studentScopeId AND bookId = :bookId LIMIT 1")
    suspend fun find(studentScopeId: String, bookId: String): BookReadingProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: BookReadingProgressEntity)

    @Transaction
    suspend fun upsertIfNotOlder(progress: BookReadingProgressEntity) {
        val current = find(progress.studentScopeId, progress.bookId)
        if (current == null || progress.updatedAtEpochMillis > current.updatedAtEpochMillis) {
            upsert(progress)
        }
    }

    @Query("DELETE FROM book_reading_progress WHERE studentScopeId = :studentScopeId AND bookId = :bookId")
    suspend fun delete(studentScopeId: String, bookId: String): Int

    @Query("DELETE FROM book_reading_progress WHERE studentScopeId = :studentScopeId")
    suspend fun deleteStudentScope(studentScopeId: String): Int
}

class BookReadingProgressRepository(private val dao: BookReadingProgressDao) {
    fun observe(policy: StudentExperiencePolicy, bookId: String): Flow<BookReadingProgressEntity?> =
        if (!policy.isConfigured || bookId.isBlank() ||
            !policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)
        ) kotlinx.coroutines.flow.flowOf(null)
        else dao.observe(policy.studentScopeId, bookId.trim())

    suspend fun save(progress: BookReadingProgressEntity, policy: StudentExperiencePolicy) {
        require(policy.isConfigured &&
            policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) &&
            progress.studentScopeId == policy.studentScopeId
        ) { "book progress is outside the active student's institution scope" }
        require(progress.isValid()) { "invalid book reading progress" }
        dao.upsertIfNotOlder(progress.copy(studentScopeId = progress.studentScopeId.trim(), bookId = progress.bookId.trim()))
    }

    suspend fun delete(policy: StudentExperiencePolicy, bookId: String): Int {
        if (!policy.isConfigured || bookId.isBlank() ||
            !policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)
        ) return 0
        return dao.delete(policy.studentScopeId, bookId.trim())
    }

    @Deprecated("Use the StudentExperiencePolicy overload to enforce active student scope.")
    fun observe(studentScopeId: String, bookId: String): Flow<BookReadingProgressEntity?> =
        if (studentScopeId.isBlank() || bookId.isBlank()) kotlinx.coroutines.flow.flowOf(null)
        else dao.observe(studentScopeId.trim(), bookId.trim())

    @Deprecated("Use the StudentExperiencePolicy overload to enforce active student scope.")
    suspend fun save(progress: BookReadingProgressEntity) {
        require(progress.isValid()) { "invalid book reading progress" }
        dao.upsertIfNotOlder(progress.copy(studentScopeId = progress.studentScopeId.trim(), bookId = progress.bookId.trim()))
    }

    @Deprecated("Use the StudentExperiencePolicy overload to enforce active student scope.")
    suspend fun delete(studentScopeId: String, bookId: String): Int {
        if (studentScopeId.isBlank() || bookId.isBlank()) return 0
        return dao.delete(studentScopeId.trim(), bookId.trim())
    }
}
