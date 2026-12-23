package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyAchievementCatalogTest {
    @Test
    fun unlocksFirstTaskAtOneCompletedTask() {
        val achievements = StudyAchievementCatalog.evaluate(1, 0)
        assertTrue(achievements.first { it.id == "first_task" }.unlocked)
        assertFalse(achievements.first { it.id == "five_tasks" }.unlocked)
    }

    @Test
    fun unlocksTaskMilestonesAtExactThresholds() {
        val achievements = StudyAchievementCatalog.evaluate(10, 0)
        listOf("first_task", "five_tasks", "ten_tasks").forEach { id ->
            assertTrue(achievements.first { it.id == id }.unlocked)
        }
        listOf("twenty_tasks", "fifty_tasks").forEach { id ->
            assertFalse(achievements.first { it.id == id }.unlocked)
        }
    }

    @Test
    fun experienceMilestonesAreIndependentFromTaskCount() {
        val achievements = StudyAchievementCatalog.evaluate(0, 100)
        assertTrue(achievements.first { it.id == "xp_30" }.unlocked)
        assertTrue(achievements.first { it.id == "xp_100" }.unlocked)
        assertFalse(achievements.first { it.id == "xp_250" }.unlocked)
    }

    @Test
    fun progressIsClampedAndNegativeInputsBecomeZero() {
        val over = StudyAchievementCatalog.evaluate(99, 999).first { it.id == "ten_tasks" }
        assertEquals(10, over.progress)
        assertTrue(over.unlocked)
        val negative = StudyAchievementCatalog.evaluate(-1, -5)
        assertTrue(negative.none { it.unlocked })
        assertEquals(0, negative.first().progress)
    }

    @Test
    fun subjectMilestonesAreIndependentFromTaskAndExperienceMilestones() {
        val achievements = StudyAchievementCatalog.evaluate(
            completedTasks = 0,
            experience = 0,
            completedSubjects = 4
        )
        assertTrue(achievements.first { it.id == "two_subjects" }.unlocked)
        assertTrue(achievements.first { it.id == "four_subjects" }.unlocked)
        assertFalse(achievements.first { it.id == "six_subjects" }.unlocked)
        assertFalse(achievements.first { it.id == "first_task" }.unlocked)
    }

    @Test
    fun extendedTaskAndExperienceMilestonesUseExactThresholds() {
        val achievements = StudyAchievementCatalog.evaluate(50, 500)
        assertTrue(achievements.first { it.id == "twenty_tasks" }.unlocked)
        assertTrue(achievements.first { it.id == "fifty_tasks" }.unlocked)
        assertTrue(achievements.first { it.id == "xp_500" }.unlocked)
        assertEquals(50, achievements.first { it.id == "fifty_tasks" }.progress)
    }
}
