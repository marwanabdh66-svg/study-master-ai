package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quiz_attempts",
    primaryKeys = ["attemptId", "studentScopeId"],
    indices = [
        Index(value = ["studentScopeId", "subjectId", "submittedAtEpochMillis"]),
        Index(value = ["institutionId", "subjectId", "submittedAtEpochMillis"])
    ]
)
data class QuizAttemptEntity(
    @PrimaryKey val attemptId: String,
    val institutionId: String,
    val subjectId: String,
    val totalQuestions: Int,
    val answeredQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val unansweredQuestions: Int,
    val percentage: Int,
    val submittedAtEpochMillis: Long,
    @ColumnInfo(defaultValue = "''")
    val studentScopeId: String = ""
)
