package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentAgePresentationTest {
    @Test
    fun youngChildGetsPlayfulVisualIdentity() {
        val result = StudentAgePresentationResolver.resolve("8")
        assertEquals("CHILD", result.modeId)
        assertTrue(result.usesPlayfulLanguage)
        assertEquals("PLAYFUL", result.illustrationStyle)
        assertEquals("🧸", result.mascotEmoji)
        assertEquals("🌈", result.heroEmoji)
    }

    @Test
    fun preteenGetsCuriousVisualIdentity() {
        val result = StudentAgePresentationResolver.resolve("11")
        assertEquals("PRETEEN", result.modeId)
        assertEquals("CURIOUS", result.illustrationStyle)
        assertEquals("🦊", result.mascotEmoji)
    }

    @Test
    fun teenagerGetsModernVisualIdentity() {
        val result = StudentAgePresentationResolver.resolve("16")
        assertEquals("TEEN", result.modeId)
        assertEquals("MODERN", result.illustrationStyle)
        assertEquals("🚀", result.mascotEmoji)
        assertEquals("🎯", result.heroEmoji)
    }

    @Test
    fun adultGetsProfessionalVisualIdentity() {
        val result = StudentAgePresentationResolver.resolve("22")
        assertEquals("ADULT", result.modeId)
        assertEquals("PROFESSIONAL", result.illustrationStyle)
        assertEquals("🎓", result.mascotEmoji)
    }

    @Test
    fun invalidAgeUsesNeutralVisualDefaults() {
        val result = StudentAgePresentationResolver.resolve("unknown")
        assertEquals("GENERAL", result.modeId)
        assertEquals("CLEAN", result.illustrationStyle)
        assertEquals("📘", result.heroEmoji)
    }
}
