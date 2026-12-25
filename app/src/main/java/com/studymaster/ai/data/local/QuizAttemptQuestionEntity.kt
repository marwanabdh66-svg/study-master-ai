package com.studymaster.ai.data.local

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "quiz_attempt_questions",
    primaryKeys = ["attemptId", "studentScopeId", "questionId"],
    indices = [
        Index(value = ["studentScopeId", "attemptId"]),
        Index(value = ["studentScopeId", "questionId"])
    ]
)
data class QuizAttemptQuestionEntity(
    val attemptId: String,
    val studentScopeId: String,
    val questionId: String,
    val questionOrder: Int,
    val subjectId: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val selectedOptionIndex: Int?,
    val correctOptionIndex: Int,
    val explanation: String,
    val isCorrect: Boolean
)
