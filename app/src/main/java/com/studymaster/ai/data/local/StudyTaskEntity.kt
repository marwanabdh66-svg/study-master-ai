package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_tasks",
    primaryKeys = ["taskId", "studentScopeId"],
    indices = [
        Index(value = ["studentScopeId", "dueAtEpochMillis"]),
        Index(value = ["studentScopeId", "isCompleted"])
    ]
)
data class StudyTaskEntity(
    @PrimaryKey val taskId: String,
    val title: String,
    val subjectName: String,
    val estimatedMinutes: Int,
    val priority: Int,
    val dueAtEpochMillis: Long? = null,
    val isCompleted: Boolean = false,
    val updatedAtEpochMillis: Long,
    @ColumnInfo(defaultValue = "''")
    val studentScopeId: String = ""
)
