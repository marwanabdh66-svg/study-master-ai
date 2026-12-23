package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class StudyTaskRepository(private val dao: StudyTaskDao) {
    fun observeAll(studentScopeId: String): Flow<List<StudyTaskEntity>> =
        if (studentScopeId.isBlank()) flowOf(emptyList()) else dao.observeTasks(studentScopeId)

    fun observePending(studentScopeId: String): Flow<List<StudyTaskEntity>> =
        if (studentScopeId.isBlank()) flowOf(emptyList()) else dao.observePendingTasks(studentScopeId)

    suspend fun save(task: StudyTaskEntity) {
        require(task.taskId.isNotBlank() && task.title.isNotBlank() && task.subjectName.isNotBlank())
        require(task.studentScopeId.isNotBlank()) { "student scope is required" }
        require(task.estimatedMinutes > 0 && task.priority in 1..5)
        require(task.updatedAtEpochMillis >= 0)
        dao.upsert(task)
    }

    suspend fun setCompleted(taskId: String, studentScopeId: String, completed: Boolean, nowEpochMillis: Long): Boolean {
        require(taskId.isNotBlank() && studentScopeId.isNotBlank() && nowEpochMillis >= 0)
        return dao.setCompleted(taskId, studentScopeId, completed, nowEpochMillis) > 0
    }

    suspend fun delete(taskId: String, studentScopeId: String) {
        require(taskId.isNotBlank() && studentScopeId.isNotBlank())
        dao.delete(taskId, studentScopeId)
    }
}
