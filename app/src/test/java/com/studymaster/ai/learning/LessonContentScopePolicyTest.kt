package com.studymaster.ai.learning

import org.junit.Assert.*
import org.junit.Test

class LessonContentScopePolicyTest {
    private fun scope(
        student: String = "student-a",
        institution: String = "sanaa-school-1",
        system: String? = "SANAA",
        year: String = "1448",
        subject: String = "science"
    ) = LessonAcademicScope(
        student, institution, "SCHOOL", system, "الثامن الأساسي",
        null, null, null, "الفصل الأول", year, subject
    )

    private fun candidate(academicScope: LessonAcademicScope = scope()) = ScopedLessonContent(
        InteractiveLesson(
            "lesson-1", academicScope.institutionId, academicScope.subjectId, "درس العلوم",
            "https://example.edu/official-source", listOf(LessonStep("s1", "الخطوة الأولى", "شرح موثق"))
        ),
        academicScope, true, "rev-1"
    )

    @Test fun exactScopeIsVisible() {
        assertTrue(LessonContentScopePolicy.isVisibleTo(candidate(), scope()))
    }

    @Test fun rejectsOtherStudentInstitutionSystemGradeAndYear() {
        val base = candidate()
        assertFalse(LessonContentScopePolicy.isVisibleTo(base, scope(student = "student-b")))
        assertFalse(LessonContentScopePolicy.isVisibleTo(base, scope(institution = "aden-school-1")))
        assertFalse(LessonContentScopePolicy.isVisibleTo(base, scope(system = "ADEN")))
        assertFalse(LessonContentScopePolicy.isVisibleTo(base, scope(year = "1447")))
        assertFalse(LessonContentScopePolicy.isVisibleTo(base, scope().copy(gradeOrLevel = "التاسع الأساسي")))
    }

    @Test fun unverifiedOrUnversionedContentIsHidden() {
        assertFalse(LessonContentScopePolicy.isVisibleTo(candidate().copy(sourceVerified = false), scope()))
        assertFalse(LessonContentScopePolicy.isVisibleTo(candidate().copy(contentRevision = ""), scope()))
    }

    @Test fun lessonInstitutionAndSubjectMustMatchScope() {
        val mismatch = candidate().copy(lesson = candidate().lesson.copy(subjectId = "math"))
        assertFalse(LessonContentScopePolicy.isVisibleTo(mismatch, scope()))
    }
}
