package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BookReadingProgressRepositoryTest {
    private class FakeDao : BookReadingProgressDao {
        var saved: BookReadingProgressEntity? = null
        override fun observe(studentScopeId: String, bookId: String): Flow<BookReadingProgressEntity?> =
            flowOf(saved?.takeIf { it.studentScopeId == studentScopeId && it.bookId == bookId })

        override suspend fun upsert(progress: BookReadingProgressEntity) {
            saved = progress
        }

        override suspend fun delete(studentScopeId: String, bookId: String): Int {
            val matched = saved?.let { it.studentScopeId == studentScopeId && it.bookId == bookId } == true
            if (matched) saved = null
            return if (matched) 1 else 0
        }

        override suspend fun deleteStudentScope(studentScopeId: String): Int {
            val matched = saved?.studentScopeId == studentScopeId
            if (matched) saved = null
            return if (matched) 1 else 0
        }
    }

    @Test
    fun saveNormalizesScopeAndBookIdentifiers() = runBlocking {
        val dao = FakeDao()
        val repository = BookReadingProgressRepository(dao)
        repository.save(
            BookReadingProgressEntity(" student-1 ", " book-1 ", 2, 1.25f, 10L)
        )
        assertEquals("student-1", dao.saved?.studentScopeId)
        assertEquals("book-1", dao.saved?.bookId)
    }

    @Test
    fun rejectsInvalidProgressAndDoesNotExposeBlankScope() = runBlocking {
        val dao = FakeDao()
        val repository = BookReadingProgressRepository(dao)
        assertFalse(runCatching {
            repository.save(BookReadingProgressEntity("student-1", "book-1", -1, 1f, 10L))
        }.isSuccess)
        assertEquals(null, repository.observe(" ", "book-1").let { flow ->
            kotlinx.coroutines.flow.first(flow)
        })
    }

    @Test
    fun deletesOnlyTheRequestedStudentAndBook() = runBlocking {
        val dao = FakeDao()
        val repository = BookReadingProgressRepository(dao)
        repository.save(BookReadingProgressEntity("student-1", "book-1", 2, 1f, 10L))
        assertEquals(0, repository.delete("student-2", "book-1"))
        assertEquals(1, repository.delete("student-1", "book-1"))
    }
}
