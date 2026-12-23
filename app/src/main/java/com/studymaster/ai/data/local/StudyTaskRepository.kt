package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class StudyTaskRepository(private val dao: StudyTaskDao) {
    fun observeAll(policy: StudentExperiencePolicy): Flow<List<StudyTaskEntity>> =
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId)) {
            flowOf(emptyList())
        } else dao.observeTasks(policy.studentScopeId)

    fun observePending(policy: StudentExperiencePolicy): Flow<List<StudyTaskEntity>> =
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId)) {
            flowOf(emptyList())
        } else dao.observePendingTasks(policy.studentScopeId)

    suspend fun save(task: StudyTaskEntity, policy: StudentExperiencePolicy) {
        require(policy.ownsStudentScope(task.studentScopeId)) {
            "task is outside the active student's scope"
        }
        require(task.taskId.isNotBlank() && task.title.isNotBlank() && task.subjectName.isNotBlank())
        require(task.estimatedMinutes > 0 && task.priority in 1..5)
        require(task.updatedAtEpochMillis >= 0)
        dao.upsert(task)
    }

    suspend fun setCompleted(
        taskId: String,
        policy: StudentExperiencePolicy,
        completed: Boolean,
        nowEpochMillis: Long
    ): Boolean {
        require(taskId.isNotBlank() && policy.ownsStudentScope(policy.studentScopeId) && nowEpochMillis >= 0)
        return dao.setCompleted(taskId, policy.studentScopeId, completed, nowEpochMillis) > 0
    }

    suspend fun delete(taskId: String, policy: StudentExperiencePolicy) {
        require(taskId.isNotBlank() && policy.ownsStudentScope(policy.studentScopeId))
        dao.delete(taskId, policy.studentScopeId)
    }
}
