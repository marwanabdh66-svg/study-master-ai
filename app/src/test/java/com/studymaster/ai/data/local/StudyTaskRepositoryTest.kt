package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyTaskRepositoryTest {
    private class FakeTaskDao : StudyTaskDao {
        val tasks = mutableListOf<StudyTaskEntity>()
        var lastUpdatedScope = ""

        override fun observeTasks(studentScopeId: String): Flow<List<StudyTaskEntity>> =
            flowOf(tasks.filter { it.studentScopeId == studentScopeId })

        override fun observePendingTasks(studentScopeId: String): Flow<List<StudyTaskEntity>> =
            flowOf(tasks.filter { it.studentScopeId == studentScopeId && !it.isCompleted })

        override suspend fun upsert(task: StudyTaskEntity) {
            tasks.removeAll { it.taskId == task.taskId && it.studentScopeId == task.studentScopeId }
            tasks.add(task)
        }

        override suspend fun setCompleted(
            taskId: String,
            studentScopeId: String,
            completed: Boolean,
            updatedAt: Long
        ): Int {
            lastUpdatedScope = studentScopeId
            val index = tasks.indexOfFirst { it.taskId == taskId && it.studentScopeId == studentScopeId }
            if (index < 0) return 0
            tasks[index] = tasks[index].copy(isCompleted = completed, updatedAtEpochMillis = updatedAt)
            return 1
        }

        override suspend fun delete(taskId: String, studentScopeId: String): Int {
            val before = tasks.size
            tasks.removeAll { it.taskId == taskId && it.studentScopeId == studentScopeId }
            return before - tasks.size
        }
    }

    private fun schoolPolicy(studentId: String = "student-a"): StudentExperiencePolicy =
        StudentExperiencePolicy.resolve(
            StudentStudyProfile(
                studentId = studentId,
                studentName = "طالب",
                studentAge = "15",
                educationTrack = "مدرسي",
                region = "صنعاء",
                schoolSystem = "صنعاء",
                schoolName = "مدرسة تجريبية",
                institutionId = "ye-school-صنعاء-صنعاء",
                grade = "الثامن الأساسي"
            )
        )

    @Test
    fun taskCannotBeSavedUnderAnotherStudentScope() = runBlocking {
        val dao = FakeTaskDao()
        val repository = StudyTaskRepository(dao)
        val policy = schoolPolicy()
        val task = StudyTaskEntity(
            taskId = "task-1",
            title = "حل الواجب",
            subjectName = "الرياضيات",
            estimatedMinutes = 30,
            priority = 3,
            updatedAtEpochMillis = 1L,
            studentScopeId = policy.studentScopeId
        )
        repository.save(task, policy)
        assertEquals(1, dao.tasks.size)

        val foreignTask = task.copy(taskId = "task-2", studentScopeId = schoolPolicy("student-b").studentScopeId)
        val rejected = runCatching { repository.save(foreignTask, policy) }.isFailure
        assertTrue(rejected)
        assertEquals(1, dao.tasks.size)
    }

    @Test
    fun completionAndDeletionAreRestrictedToCurrentStudentScope() = runBlocking {
        val dao = FakeTaskDao()
        val repository = StudyTaskRepository(dao)
        val policy = schoolPolicy()
        val task = StudyTaskEntity(
            taskId = "task-1",
            title = "مراجعة",
            subjectName = "العلوم",
            estimatedMinutes = 20,
            priority = 2,
            updatedAtEpochMillis = 1L,
            studentScopeId = policy.studentScopeId
        )
        repository.save(task, policy)
        assertTrue(repository.setCompleted("task-1", policy, true, 2L))
        assertEquals(policy.studentScopeId, dao.lastUpdatedScope)
        assertFalse(repository.setCompleted("task-1", schoolPolicy("student-b"), true, 3L))
        repository.delete("task-1", policy)
        assertTrue(dao.tasks.isEmpty())
    }
}
