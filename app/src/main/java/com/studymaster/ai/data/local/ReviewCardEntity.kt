package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "review_cards",
    primaryKeys = ["cardId", "institutionId", "studentScopeId"],
    indices = [
        Index(value = ["studentScopeId", "institutionId", "subjectId", "dueAtEpochMillis"]),
        Index(value = ["studentScopeId", "institutionId", "cardId"], unique = true)
    ]
)
data class ReviewCardEntity(
    val cardId: String,
    val institutionId: String,
    val subjectId: String,
    val prompt: String,
    val expectedAnswer: String,
    val repetitionCount: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val dueAtEpochMillis: Long = 0L,
    val lastReviewedAtEpochMillis: Long? = null,
    val updatedAtEpochMillis: Long,
    @ColumnInfo(defaultValue = "''")
    val studentScopeId: String = ""
)
