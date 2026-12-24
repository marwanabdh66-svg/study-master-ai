package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class QuestionBankSelectorTest {
    private fun question(id: String, institution: String, subject: String, difficulty: Int = 1) =
        QuizQuestion(id, institution, subject, "سؤال $id", listOf("أ", "ب"), 0, difficulty = difficulty)

    @Test fun neverMixesInstitutionsOrSubjects() {
        val selected = QuestionBankSelector.select(
            "sanaa-university", "biology",
            listOf(
                question("1", "sanaa-university", "biology"),
                question("2", "aden-university", "biology"),
                question("3", "sanaa-university", "chemistry")
            ),
            limit = 10
        )
        assertEquals(listOf("1"), selected.map { it.id })
    }

    @Test fun appliesDifficultyAndLimit() {
        val selected = QuestionBankSelector.select(
            "school-sanaa", "math",
            listOf(
                question("1", "school-sanaa", "math", 1),
                question("2", "school-sanaa", "math", 2),
                question("3", "school-sanaa", "math", 2)
            ),
            limit = 1,
            difficulty = 2
        )
        assertEquals(listOf("2"), selected.map { it.id })
    }

    @Test fun strictSelectionNeverFallsBackAcrossGradeSystemOrAcademicYear() {
        val requested = QuizQuestionScope(
            "school-sanaa", "science", "SANAA", "الثامن الأساسي",
            null, null, null, "الفصل الأول", "1448"
        )
        fun scoped(id: String, scope: QuizQuestionScope?) =
            question(id, "school-sanaa", "science").copy(academicScope = scope)
        val selected = QuestionBankSelector.selectScoped(
            requested,
            listOf(
                scoped("exact", requested),
                scoped("other-grade", requested.copy(gradeOrLevel = "التاسع الأساسي")),
                scoped("other-system", requested.copy(schoolSystem = "ADEN")),
                scoped("old-year", requested.copy(academicYear = "1447")),
                scoped("other-subject", requested.copy(subjectId = "math")),
                scoped("unscoped", null)
            ),
            limit = 20
        )
        assertEquals(listOf("exact"), selected.map { it.id })
    }

    @Test(expected = IllegalArgumentException::class)
    fun strictSelectionRejectsInvalidAcademicScope() {
        QuestionBankSelector.selectScoped(
            QuizQuestionScope("", "science", "SANAA", "الثامن", null, null, null, "الأول", "1448"),
            emptyList(),
            limit = 5
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidQuestionBank() {
        QuestionBankSelector.select(
            "school-sanaa", "math",
            listOf(question("same", "school-sanaa", "math"), question("same", "school-sanaa", "math")),
            limit = 5
        )
    }
}
