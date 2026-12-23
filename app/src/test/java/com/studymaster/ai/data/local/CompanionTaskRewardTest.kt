package com.studymaster.ai.data.local

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionTaskRewardTest {
    @Test
    fun sameTaskIsRewardedOnlyOnceForSameStudent() {
        val preferences = mutablePreferencesOf()

        assertTrue(applyTaskCompanionReward(preferences, "task-1", "student-a"))
        assertFalse(applyTaskCompanionReward(preferences, "task-1", "student-a"))

        assertEquals("5", preferences[experienceKey("student-a")])
    }

    @Test
    fun differentStudentsHaveIndependentRewardsForSameTask() {
        val preferences = mutablePreferencesOf()

        assertTrue(applyTaskCompanionReward(preferences, "task-1", "student-a"))
        assertTrue(applyTaskCompanionReward(preferences, "task-1", "student-b"))

        assertEquals("5", preferences[experienceKey("student-a")])
        assertEquals("5", preferences[experienceKey("student-b")])
    }

    @Test
    fun differentTasksCanEachAwardExperience() {
        val preferences = mutablePreferencesOf()

        assertTrue(applyTaskCompanionReward(preferences, "task-1", "student-a"))
        assertTrue(applyTaskCompanionReward(preferences, "task-2", "student-a"))

        assertEquals("10", preferences[experienceKey("student-a")])
    }

    @Test
    fun rewardIsCappedAtOneMillionExperience() {
        val preferences = mutablePreferencesOf()
        preferences[experienceKey("student-a")] = "999999"

        assertTrue(applyTaskCompanionReward(preferences, "task-1", "student-a", points = 50))

        assertEquals("1000000", preferences[experienceKey("student-a")])
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankTaskIdIsRejected() {
        applyTaskCompanionReward(mutablePreferencesOf(), " ", "student-a")
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankStudentIdIsRejected() {
        applyTaskCompanionReward(mutablePreferencesOf(), "task-1", " ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonPositivePointsAreRejected() {
        applyTaskCompanionReward(mutablePreferencesOf(), "task-1", "student-a", points = 0)
    }

    private fun experienceKey(studentId: String) =
        stringPreferencesKey("companion_experience_" + token(studentId))

    private fun token(value: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }
}
