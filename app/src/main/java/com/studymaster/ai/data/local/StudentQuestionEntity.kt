package com.studymaster.ai.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Student-authored offline question. It is never presented as an official curriculum
 * question unless an external review process explicitly changes its verification state.
 */
@Entity(
    tableName = "student_question_bank",
    primaryKeys = ["questionId", "studentScopeId"],
    indices = [
        Index(value = ["studentScopeId", "institutionId", "subjectId", "gradeOrLevel", "semester", "academicYear"]),
        Index(value = ["studentScopeId", "institutionId", "subjectId", "questionId"], unique = true)
    ]
)
data class StudentQuestionEntity(
    @PrimaryKey val questionId: String,
    val studentScopeId: String,
    val institutionId: String,
    val subjectId: String,
    val gradeOrLevel: String,
    val semester: String,
    val academicYear: String,
    val schoolSystem: String,
    val college: String,
    val department: String,
    val program: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int,
    val explanation: String,
    val difficulty: Int,
    val sourceReference: String?,
    @ColumnInfo(defaultValue = "'STUDENT_AUTHORED'")
    val verificationState: String = "STUDENT_AUTHORED",
    val updatedAtEpochMillis: Long
) {
    fun isValid(): Boolean =
        questionId.isNotBlank() && studentScopeId.isNotBlank() && institutionId.isNotBlank() &&
            subjectId.isNotBlank() && gradeOrLevel.isNotBlank() && semester.isNotBlank() &&
            academicYear.isNotBlank() && prompt.isNotBlank() &&
            listOf(optionA, optionB, optionC, optionD).all { it.isNotBlank() } &&
            correctOptionIndex in 0..3 && difficulty in 1..5 &&
            verificationState == "STUDENT_AUTHORED" && updatedAtEpochMillis >= 0 &&
            (sourceReference == null || sourceReference.length <= 2048)
}
