package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "quiz_draft_questions",
    primaryKeys = ["attemptId", "studentScopeId", "questionId"],
    indices = [
        Index(value = ["studentScopeId", "subjectId"]),
        Index(value = ["studentScopeId", "attemptId"])
    ]
)
data class QuizDraftQuestionEntity(
    val attemptId: String,
    val studentScopeId: String,
    val institutionId: String,
    val subjectId: String,
    val questionId: String,
    val questionOrder: Int,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int,
    val explanation: String,
    val selectedOptionIndex: Int?,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val startedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)
