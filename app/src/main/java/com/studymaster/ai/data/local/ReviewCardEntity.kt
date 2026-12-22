package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_cards",
    indices = [
        Index(value = ["institutionId", "subjectId", "dueAtEpochMillis"]),
        Index(value = ["institutionId", "cardId"], unique = true)
    ]
)
data class ReviewCardEntity(
    @PrimaryKey val cardId: String,
    val institutionId: String,
    val subjectId: String,
    val prompt: String,
    val expectedAnswer: String,
    val repetitionCount: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val dueAtEpochMillis: Long = 0L,
    val lastReviewedAtEpochMillis: Long? = null,
    val updatedAtEpochMillis: Long
)
