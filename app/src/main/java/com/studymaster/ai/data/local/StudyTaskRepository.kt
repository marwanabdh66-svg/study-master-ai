package com.studymaster.ai.data.local

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class StudyTaskRepository(
    private val dao: StudyTaskDao,
    private val database: StudyMasterDatabase? = null
) {
    fun observeAll(policy: StudentExperiencePolicy): Flow<List<StudyTaskEntity>> =
        if (!policy.isConfigured || !policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)) {
            flowOf(emptyList())
        } else dao.observeTasks(policy.studentScopeId)

    fun observePending(policy: StudentExperiencePolicy): Flow<List<StudyTaskEntity>> =
        if (!policy.isConfigured || !policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)) {
            flowOf(emptyList())
        } else dao.observePendingTasks(policy.studentScopeId)

    suspend fun save(task: StudyTaskEntity, policy: StudentExperiencePolicy) {
        require(policy.ownsInstitutionScope(task.studentScopeId, policy.contentScope.institutionId)) {
            "task is outside the active student's scope"
        }
        require(task.taskId.isNotBlank() && task.title.isNotBlank() && task.subjectName.isNotBlank())
        require(task.estimatedMinutes > 0 && task.priority in 1..5)
        require(task.updatedAtEpochMillis >= 0)
        inDatabaseTransaction {
            dao.upsert(task)
            recordChange(task.studentScopeId, task.taskId, "UPSERT", task.updatedAtEpochMillis)
        }
    }

    suspend fun setCompleted(
        taskId: String,
        policy: StudentExperiencePolicy,
        completed: Boolean,
        nowEpochMillis: Long
    ): Boolean {
        require(taskId.isNotBlank() && policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId) && nowEpochMillis >= 0)
        return inDatabaseTransaction {
            val updated = dao.setCompleted(taskId, policy.studentScopeId, completed, nowEpochMillis) > 0
            if (updated) recordChange(policy.studentScopeId, taskId, "UPSERT", nowEpochMillis)
            updated
        }
    }

    suspend fun delete(taskId: String, policy: StudentExperiencePolicy) {
        require(taskId.isNotBlank() && policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        inDatabaseTransaction {
            val deleted = dao.delete(taskId, policy.studentScopeId)
            if (deleted > 0) {
                recordChange(policy.studentScopeId, taskId, "DELETE", System.currentTimeMillis())
            }
        }
    }

    private suspend fun recordChange(
        studentScopeId: String,
        taskId: String,
        operation: String,
        timestamp: Long
    ) {
        database?.studentSyncDao()?.appendLocalChange(
            StudentSyncChangeEntity(
                changeId = UUID.randomUUID().toString(),
                studentScopeId = studentScopeId,
                revision = 1L,
                entityType = "study_task",
                entityId = taskId,
                operation = operation,
                payloadDigest = null,
                createdAtEpochMillis = timestamp.coerceAtLeast(1L)
            )
        )
    }

    private suspend fun <T> inDatabaseTransaction(block: suspend () -> T): T {
        val db = database ?: return block()
        return db.withTransaction { block() }
    }
}
