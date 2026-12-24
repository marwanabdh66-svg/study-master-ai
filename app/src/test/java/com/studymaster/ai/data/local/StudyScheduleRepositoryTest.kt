package com.studymaster.ai.data.local

import com.studymaster.ai.learning.StudyScheduleBlock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StudyScheduleRepositoryTest {
    private class FakeDao : StudyScheduleBlockDao {
        val rows = mutableListOf<StudyScheduleBlockEntity>()
        override fun observeForStudent(studentScopeId: String): Flow<List<StudyScheduleBlockEntity>> =
            flowOf(rows.filter { it.studentScopeId == studentScopeId })

        override suspend fun deleteForStudent(studentScopeId: String): Int {
            val before = rows.size
            rows.removeAll { it.studentScopeId == studentScopeId }
            return before - rows.size
        }

        override suspend fun insertAll(blocks: List<StudyScheduleBlockEntity>) {
            rows.addAll(blocks)
        }

        override suspend fun replaceForStudent(
            studentScopeId: String,
            blocks: List<StudyScheduleBlockEntity>
        ) {
            require(blocks.all { it.studentScopeId == studentScopeId && it.isValid() })
            deleteForStudent(studentScopeId)
            insertAll(blocks)
        }
    }

    private fun policy(studentId: String = "schedule-student"): StudentExperiencePolicy =
        StudentExperiencePolicy.resolve(
            StudentStudyProfile(
                studentId = studentId,
                studentName = "طالب",
                studentAge = "20",
                educationTrack = "جامعي",
                institutionId = "ye-univ-sanaa",
                college = "كلية العلوم",
                department = "قسم الكيمياء",
                program = "الكيمياء",
                level = "الأول",
                semester = "الفصل الأول"
            )
        )

    private fun block(taskId: String, start: Int, end: Int) = StudyScheduleBlock(
        taskId = taskId,
        title = "مراجعة " + taskId,
        dayOfWeek = 2,
        startMinute = start,
        endMinute = end,
        isPartial = false
    )

    @Test fun replacesScheduleOnlyInsideTheActiveStudentScope() = runBlocking {
        val dao = FakeDao()
        val repository = StudyScheduleRepository(dao)
        val active = policy()
        val other = policy("another-student")
        repository.replace(active, listOf(block("task-a", 480, 525)), 10L)
        repository.replace(other, listOf(block("task-b", 540, 570)), 11L)
        assertEquals(2, dao.rows.size)
        assertEquals(setOf(active.studentScopeId, other.studentScopeId), dao.rows.map { it.studentScopeId }.toSet())
        repository.replace(active, listOf(block("task-c", 600, 630)), 12L)
        assertEquals(setOf("task-b", "task-c"), dao.rows.map { it.taskId }.toSet())
    }

    @Test fun rejectsOverlappingOrUnconfiguredSchedules() {
        runBlocking {
            val repository = StudyScheduleRepository(FakeDao())
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking {
                    repository.replace(policy(), listOf(block("a", 480, 530), block("b", 520, 560)), 1L)
                }
            }
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repository.replace(policy(""), emptyList(), 1L) }
            }
        }
    }
}
