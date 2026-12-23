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
        assertTrue(achievements.filter { it.id.endsWith("tasks") || it.id == "first_task" }.all { it.unlocked })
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
}
