package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyAchievementCatalogTest {
    @Test fun unlocksTaskMilestonesAtExactThresholds() {
        val achievements = StudyAchievementCatalog.evaluate(10)
        listOf("first_task", "five_tasks", "ten_tasks").forEach { id ->
            assertTrue(achievements.first { it.id == id }.unlocked)
        }
        listOf("twenty_tasks", "fifty_tasks").forEach { id ->
            assertFalse(achievements.first { it.id == id }.unlocked)
        }
    }

    @Test fun taskProgressIsClampedAndNegativeInputsBecomeZero() {
        val over = StudyAchievementCatalog.evaluate(99).first { it.id == "ten_tasks" }
        assertEquals(10, over.progress)
        assertTrue(over.unlocked)
        val negative = StudyAchievementCatalog.evaluate(-1)
        assertTrue(negative.none { it.unlocked })
        assertEquals(0, negative.first().progress)
    }

    @Test fun subjectMilestonesAreIndependentFromTaskMilestones() {
        val achievements = StudyAchievementCatalog.evaluate(completedTasks = 0, completedSubjects = 4)
        assertTrue(achievements.first { it.id == "two_subjects" }.unlocked)
        assertTrue(achievements.first { it.id == "four_subjects" }.unlocked)
        assertFalse(achievements.first { it.id == "six_subjects" }.unlocked)
        assertFalse(achievements.first { it.id == "first_task" }.unlocked)
    }

    @Test fun longTermTaskAndSubjectMilestonesUseExactThresholds() {
        val achievements = StudyAchievementCatalog.evaluate(100, 10)
        listOf("hundred_tasks", "ten_subjects").forEach { id ->
            assertTrue(achievements.first { it.id == id }.unlocked)
        }
        assertEquals(100, achievements.first { it.id == "hundred_tasks" }.progress)
        assertEquals(10, achievements.first { it.id == "ten_subjects" }.progress)
        assertTrue(achievements.none { it.id.startsWith("xp_") || it.id.startsWith("streak_") })
    }
}
