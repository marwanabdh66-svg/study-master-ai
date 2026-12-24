package com.studymaster.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentQuestionDao {
    @Query("""
        SELECT * FROM student_question_bank
        WHERE studentScopeId = :studentScopeId
          AND institutionId = :institutionId
          AND subjectId = :subjectId
          AND gradeOrLevel = :gradeOrLevel
          AND semester = :semester
          AND academicYear = :academicYear
          AND schoolSystem = :schoolSystem
          AND college = :college
          AND department = :department
          AND program = :program
          AND verificationState = 'STUDENT_AUTHORED'
        ORDER BY difficulty ASC, updatedAtEpochMillis DESC
    """)
    fun observeExactScope(
        studentScopeId: String,
        institutionId: String,
        subjectId: String,
        gradeOrLevel: String,
        semester: String,
        academicYear: String,
        schoolSystem: String,
        college: String,
        department: String,
        program: String
    ): Flow<List<StudentQuestionEntity>>

    @Query("""
        SELECT DISTINCT subjectId FROM student_question_bank
        WHERE studentScopeId = :studentScopeId
          AND institutionId = :institutionId
          AND gradeOrLevel = :gradeOrLevel
          AND semester = :semester
          AND academicYear = :academicYear
          AND schoolSystem = :schoolSystem
          AND college = :college
          AND department = :department
          AND program = :program
          AND verificationState = 'STUDENT_AUTHORED'
        ORDER BY subjectId COLLATE NOCASE ASC
    """)
    fun observeAvailableSubjectIds(
        studentScopeId: String,
        institutionId: String,
        gradeOrLevel: String,
        semester: String,
        academicYear: String,
        schoolSystem: String,
        college: String,
        department: String,
        program: String
    ): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(question: StudentQuestionEntity)

    @Query("DELETE FROM student_question_bank WHERE questionId = :questionId AND studentScopeId = :studentScopeId")
    suspend fun delete(questionId: String, studentScopeId: String): Int
}
