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


class CompanionDailyRewardTest {
    @Test
    fun dailyRewardIsGrantedOnlyOncePerStudentAndDay() {
        val preferences = mutablePreferencesOf()

        assertTrue(applyDailyCompanionReward(preferences, "2026-12-23", "student-a"))
        assertFalse(applyDailyCompanionReward(preferences, "2026-12-23", "student-a"))

        assertEquals("10", preferences[dailyExperienceKey("student-a")])
    }

    @Test
    fun dailyRewardCanBeClaimedOnANewDay() {
        val preferences = mutablePreferencesOf()

        assertTrue(applyDailyCompanionReward(preferences, "2026-12-23", "student-a"))
        assertTrue(applyDailyCompanionReward(preferences, "2026-12-24", "student-a"))

        assertEquals("20", preferences[dailyExperienceKey("student-a")])
    }

    @Test
    fun dailyRewardsAreIsolatedBetweenStudents() {
        val preferences = mutablePreferencesOf()

        assertTrue(applyDailyCompanionReward(preferences, "2026-12-23", "student-a"))
        assertTrue(applyDailyCompanionReward(preferences, "2026-12-23", "student-b"))

        assertEquals("10", preferences[dailyExperienceKey("student-a")])
        assertEquals("10", preferences[dailyExperienceKey("student-b")])
    }

    @Test
    fun dailyRewardRespectsExperienceCap() {
        val preferences = mutablePreferencesOf()
        preferences[dailyExperienceKey("student-a")] = "999995"

        assertTrue(applyDailyCompanionReward(preferences, "2026-12-23", "student-a", points = 20))

        assertEquals("1000000", preferences[dailyExperienceKey("student-a")])
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankDayIsRejected() {
        applyDailyCompanionReward(mutablePreferencesOf(), " ", "student-a")
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankStudentIsRejectedForDailyReward() {
        applyDailyCompanionReward(mutablePreferencesOf(), "2026-12-23", " ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonPositiveDailyPointsAreRejected() {
        applyDailyCompanionReward(mutablePreferencesOf(), "2026-12-23", "student-a", points = 0)
    }

    private fun dailyExperienceKey(studentId: String) =
        stringPreferencesKey("companion_experience_" + token(studentId))

    private fun token(value: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }
}
