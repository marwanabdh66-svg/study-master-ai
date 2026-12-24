package com.studymaster.ai

import com.studymaster.ai.learning.CompanionStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CompanionAvatarTest {
    @Test
    fun maleAndFemaleCompanionsHaveDistinctFantasyPalettes() {
        val male = CompanionVisualResolver.resolve(CompanionStage.EXPLORER, CompanionGender.MALE)
        val female = CompanionVisualResolver.resolve(CompanionStage.EXPLORER, CompanionGender.FEMALE)

        assertNotEquals(male.body, female.body)
        assertNotEquals(male.accent, female.accent)
        assertNotEquals(male.aura, female.aura)
    }

    @Test
    fun companionGenderChoicesHaveDistinctArabicNames() {
        assertEquals("ذكر", CompanionGender.MALE.labelAr)
        assertEquals("أنثى", CompanionGender.FEMALE.labelAr)
        assertNotEquals(CompanionGender.MALE.labelAr, CompanionGender.FEMALE.labelAr)
    }

    @Test
    fun fantasyCompanionNamesMatchTheApprovedMaleAndFemaleCharacters() {
        assertEquals("ساحر النجوم", CompanionGender.MALE.companionNameAr)
        assertEquals("ساحرة القمر", CompanionGender.FEMALE.companionNameAr)
        assertEquals("ساحر النجوم الخيالي", CompanionGender.MALE.companionDescriptionAr)
        assertEquals("ساحرة القمر الخيالية", CompanionGender.FEMALE.companionDescriptionAr)
    }

    @Test
    fun companionVisualEvolvesWithLearningStages() {
        val early = CompanionVisualResolver.resolve(CompanionStage.HATCHLING, CompanionGender.MALE)
        val advanced = CompanionVisualResolver.resolve(CompanionStage.MASTER, CompanionGender.MALE)
        val femaleEarly = CompanionVisualResolver.resolve(CompanionStage.HATCHLING, CompanionGender.FEMALE)
        val femaleAdvanced = CompanionVisualResolver.resolve(CompanionStage.MASTER, CompanionGender.FEMALE)

        assertNotEquals(early.body, advanced.body)
        assertNotEquals(femaleEarly.body, femaleAdvanced.body)
    }

    @Test
    fun everyCompanionMoodHasAStableDistinctInteractionState() {
        assertEquals(
            setOf(CompanionMood.FRIENDLY, CompanionMood.HAPPY, CompanionMood.THINKING, CompanionMood.CELEBRATING, CompanionMood.POINTING),
            CompanionMood.values().toSet()
        )
    }

    @Test
    fun everyGrowthStageHasAStableGenderSelection() {
        CompanionStage.values().forEach { stage ->
            assertEquals(
                CompanionVisualResolver.resolve(stage, CompanionGender.MALE),
                CompanionVisualResolver.resolve(stage, CompanionGender.MALE)
            )
            assertEquals(
                CompanionVisualResolver.resolve(stage, CompanionGender.FEMALE),
                CompanionVisualResolver.resolve(stage, CompanionGender.FEMALE)
            )
        }
    }
}
