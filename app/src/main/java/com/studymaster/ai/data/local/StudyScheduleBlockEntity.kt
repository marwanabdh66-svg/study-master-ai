package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "study_schedule_blocks",
    primaryKeys = ["studentScopeId", "blockId"],
    indices = [Index(value = ["studentScopeId", "dayOfWeek", "startMinute"])]
)
data class StudyScheduleBlockEntity(
    val studentScopeId: String,
    val blockId: String,
    val taskId: String,
    val title: String,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
    val isPartial: Boolean,
    val updatedAtEpochMillis: Long
) {
    fun isValid(): Boolean = studentScopeId.isNotBlank() && blockId.isNotBlank() &&
        taskId.isNotBlank() && title.isNotBlank() && dayOfWeek in 1..7 &&
        startMinute in 0 until 1440 && endMinute in 1..1440 &&
        endMinute > startMinute && updatedAtEpochMillis >= 0L
}
