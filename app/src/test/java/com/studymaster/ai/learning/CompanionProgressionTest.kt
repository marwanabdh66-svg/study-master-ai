package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CompanionProgressionTest {
    @Test
    fun startsAtEggStage() {
        val result = CompanionProgression.fromExperience(0)
        assertEquals(CompanionStage.EGG, result.stage)
        assertEquals(0f, result.progressToNext)
    }

    @Test
    fun advancesAtConfiguredThreshold() {
        val result = CompanionProgression.fromExperience(100)
        assertEquals(CompanionStage.EXPLORER, result.stage)
        assertEquals(CompanionStage.SCHOLAR, result.nextStage)
        assertEquals(0f, result.progressToNext)
    }

    @Test
    fun capsProgressAtFinalStage() {
        val result = CompanionProgression.fromExperience(900)
        assertEquals(CompanionStage.MASTER, result.stage)
        assertNull(result.nextStage)
        assertEquals(1f, result.progressToNext)
    }

    @Test
    fun negativeExperienceIsTreatedAsZero() {
        val result = CompanionProgression.fromExperience(-50)
        assertEquals(0, result.experience)
        assertEquals(CompanionStage.EGG, result.stage)
    }
}
