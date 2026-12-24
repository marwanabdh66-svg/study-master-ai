package com.studymaster.ai.data.local

import com.studymaster.ai.learning.QuizQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentQuestionBankRepository(private val dao: StudentQuestionDao) {
    fun observeAvailableSubjectIds(policy: StudentExperiencePolicy): Flow<List<String>> {
        require(policy.isConfigured && policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        val scope = policy.contentScope
        return dao.observeAvailableSubjectIds(
            studentScopeId = policy.studentScopeId,
            institutionId = scope.institutionId,
            gradeOrLevel = scope.grade.ifBlank { scope.level },
            semester = scope.semester.ifBlank { "غير محدد" },
            academicYear = scope.academicYear.ifBlank { "غير محدد" },
            schoolSystem = scope.schoolSystem,
            college = scope.college,
            department = scope.department,
            program = scope.program
        ).map { ids -> ids.map(String::trim).filter(String::isNotBlank).distinct() }
    }

    fun observeForStudent(policy: StudentExperiencePolicy, subjectId: String): Flow<List<StudentQuestionEntity>> {
        require(policy.isConfigured && policy.ownsInstitutionScope(policy.studentScopeId, policy.contentScope.institutionId))
        require(subjectId.isNotBlank())
        val scope = policy.contentScope
        return dao.observeExactScope(
            studentScopeId = policy.studentScopeId,
            institutionId = scope.institutionId,
            subjectId = subjectId.trim(),
            gradeOrLevel = scope.grade.ifBlank { scope.level },
            semester = scope.semester.ifBlank { "غير محدد" },
            academicYear = scope.academicYear.ifBlank { "غير محدد" },
            schoolSystem = scope.schoolSystem,
            college = scope.college,
            department = scope.department,
            program = scope.program
        )
    }

    suspend fun save(question: StudentQuestionEntity, policy: StudentExperiencePolicy) {
        require(policy.isConfigured && policy.ownsInstitutionScope(question.studentScopeId, question.institutionId))
        val scope = policy.contentScope
        require(question.gradeOrLevel == scope.grade.ifBlank { scope.level })
        require(question.semester == scope.semester.ifBlank { "غير محدد" })
        require(question.academicYear == scope.academicYear.ifBlank { "غير محدد" })
        require(question.schoolSystem == scope.schoolSystem && question.college == scope.college &&
            question.department == scope.department && question.program == scope.program)
        require(question.isValid())
        dao.upsert(question)
    }

    suspend fun delete(questionId: String, policy: StudentExperiencePolicy): Int {
        require(questionId.isNotBlank() && policy.ownsStudentScope(policy.studentScopeId))
        return dao.delete(questionId.trim(), policy.studentScopeId)
    }

    fun toQuizQuestion(entity: StudentQuestionEntity): QuizQuestion {
        require(entity.isValid())
        return QuizQuestion(
            id = entity.questionId,
            institutionId = entity.institutionId,
            subjectId = entity.subjectId,
            prompt = entity.prompt,
            options = listOf(entity.optionA, entity.optionB, entity.optionC, entity.optionD),
            correctOptionIndex = entity.correctOptionIndex,
            explanation = entity.explanation,
            difficulty = entity.difficulty
        )
    }
}
