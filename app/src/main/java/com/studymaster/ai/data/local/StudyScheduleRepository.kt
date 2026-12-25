package com.studymaster.ai.data.local

import com.studymaster.ai.learning.StudyScheduleBlock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.UUID

class StudyScheduleRepository(private val dao: StudyScheduleBlockDao) {
    fun observe(policy: StudentExperiencePolicy): Flow<List<StudyScheduleBlockEntity>> =
        if (!policy.isConfigured || !policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId)) {
            emptyFlow()
        } else dao.observeForStudent(policy.studentScopeId)

    suspend fun replace(
        policy: StudentExperiencePolicy,
        blocks: List<StudyScheduleBlock>,
        updatedAtEpochMillis: Long
    ) {
        require(policy.isConfigured && policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        require(updatedAtEpochMillis >= 0L)
        require(blocks.all {
            it.taskId.isNotBlank() && it.title.isNotBlank() &&
                it.dayOfWeek in 1..7 && it.startMinute in 0 until 1440 &&
                it.endMinute in 1..1440 && it.endMinute > it.startMinute
        })
        require(blocks.groupBy { it.dayOfWeek }.values.all { day ->
            val ordered = day.sortedBy { it.startMinute }
            ordered.zipWithNext().all { (first, second) -> first.endMinute <= second.startMinute }
        }) { "schedule blocks overlap" }

        val studentScopeId = policy.studentScopeId
        val entities = blocks.map { block ->
            StudyScheduleBlockEntity(
                studentScopeId = studentScopeId,
                blockId = UUID.randomUUID().toString(),
                taskId = block.taskId,
                title = block.title,
                dayOfWeek = block.dayOfWeek,
                startMinute = block.startMinute,
                endMinute = block.endMinute,
                isPartial = block.isPartial,
                updatedAtEpochMillis = updatedAtEpochMillis
            )
        }
        dao.replaceForStudent(studentScopeId, entities)
    }
}
