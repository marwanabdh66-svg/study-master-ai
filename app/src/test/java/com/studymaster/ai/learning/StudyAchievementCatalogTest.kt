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
    @Test
    fun dailyStreakMilestonesUnlockAtExactThresholds() {
        val three = StudyAchievementCatalog.evaluate(0, 0, dailyStreak = 3)
        assertTrue(three.first { it.id == "streak_3" }.unlocked)
        assertFalse(three.first { it.id == "streak_7" }.unlocked)

        val seven = StudyAchievementCatalog.evaluate(0, 0, dailyStreak = 7)
        assertTrue(seven.first { it.id == "streak_7" }.unlocked)
        assertFalse(seven.first { it.id == "streak_30" }.unlocked)

        val thirty = StudyAchievementCatalog.evaluate(0, 0, dailyStreak = 30)
        assertTrue(thirty.first { it.id == "streak_30" }.unlocked)
    }

    @Test
    fun negativeDailyStreakDoesNotUnlockStreakAchievements() {
        val achievements = StudyAchievementCatalog.evaluate(0, 0, dailyStreak = -3)
        assertFalse(achievements.any { it.id.startsWith("streak_") && it.unlocked })
        assertEquals(0, achievements.first { it.id == "streak_3" }.progress)
    }

    @Test
    fun longTermMilestonesUnlockAtOneHundredTasksAndTwoThousandFiveHundredXp() {
        val achievements = StudyAchievementCatalog.evaluate(
            completedTasks = 100,
            experience = 2500,
            completedSubjects = 10
        )
        listOf("hundred_tasks", "ten_subjects", "xp_1000", "xp_2500").forEach { id ->
            assertTrue(achievements.first { it.id == id }.unlocked)
        }
        assertEquals(100, achievements.first { it.id == "hundred_tasks" }.progress)
        assertEquals(2500, achievements.first { it.id == "xp_2500" }.progress)
    }

}
