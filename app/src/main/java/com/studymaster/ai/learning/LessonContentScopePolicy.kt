package com.studymaster.ai.learning

data class LessonAcademicScope(
    val studentScopeId: String,
    val institutionId: String,
    val educationTrack: String,
    val schoolSystem: String?,
    val gradeOrLevel: String,
    val college: String?,
    val department: String?,
    val program: String?,
    val semester: String,
    val academicYear: String,
    val subjectId: String
) {
    fun isValid(): Boolean = studentScopeId.isNotBlank() &&
        institutionId.isNotBlank() && educationTrack.isNotBlank() &&
        gradeOrLevel.isNotBlank() && semester.isNotBlank() &&
        academicYear.isNotBlank() && subjectId.isNotBlank()
}

data class ScopedLessonContent(
    val lesson: InteractiveLesson,
    val scope: LessonAcademicScope,
    val sourceVerified: Boolean,
    val contentRevision: String
)

object LessonContentScopePolicy {
    /** Exact academic identity match; no fallback to another school system or institution. */
    fun isVisibleTo(candidate: ScopedLessonContent, active: LessonAcademicScope): Boolean {
        if (!active.isValid() || !candidate.scope.isValid() || !candidate.lesson.isValid()) return false
        if (!candidate.sourceVerified || candidate.contentRevision.isBlank()) return false
        return candidate.scope == active &&
            candidate.lesson.institutionId == active.institutionId &&
            candidate.lesson.subjectId == active.subjectId
    }
}
