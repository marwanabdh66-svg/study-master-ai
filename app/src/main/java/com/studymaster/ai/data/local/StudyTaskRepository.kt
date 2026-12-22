package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow

class StudyTaskRepository(private val dao: StudyTaskDao) {
    fun observeAll(): Flow<List<StudyTaskEntity>> = dao.observeTasks()

    fun observePending(): Flow<List<StudyTaskEntity>> = dao.observePendingTasks()

    suspend fun save(task: StudyTaskEntity) {
        require(task.taskId.isNotBlank() && task.title.isNotBlank() && task.subjectName.isNotBlank())
        require(task.estimatedMinutes > 0 && task.priority in 1..5)
        require(task.updatedAtEpochMillis >= 0)
        dao.upsert(task)
    }

    suspend fun setCompleted(taskId: String, completed: Boolean, nowEpochMillis: Long): Boolean {
        require(taskId.isNotBlank() && nowEpochMillis >= 0)
        return dao.setCompleted(taskId, completed, nowEpochMillis) > 0
    }

    suspend fun delete(taskId: String) {
        require(taskId.isNotBlank())
        dao.delete(taskId)
    }
}
