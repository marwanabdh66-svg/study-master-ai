package com.studymaster.ai.learning

import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

class OfflineLearningToolkitTest {
    @Test fun verifiesRealImageSignaturesRatherThanMimeOnly() {
        val png = byteArrayOf(0x89.toByte(),0x50,0x4E,0x47,0x0D,0x0A,0x1A,0x0A)
        assertTrue(HomeworkImageBytesPolicy.hasValidSignature("image/png", png))
        assertFalse(HomeworkImageBytesPolicy.hasValidSignature("image/png", byteArrayOf(1,2,3)))
        assertFalse(HomeworkImageBytesPolicy.hasValidSignature("image/gif", png))
        assertTrue(HomeworkImageBytesPolicy.hasValidSignature("image/jpeg", byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())))
        assertTrue(HomeworkImageBytesPolicy.hasValidSignature("image/webp", "RIFF0000WEBP".toByteArray()))
        assertFalse(HomeworkImageBytesPolicy.hasValidSignature("image/webp", "RIFF0000PNG ".toByteArray()))
    }

    @Test fun scienceCalculationsAreDeterministicAndRejectZeroDenominator() {
        assertEquals(5.0, OfflineScienceAssistant.calculate("speed", 100.0, 20.0).result, 0.0)
        try {
            OfflineScienceAssistant.calculate("density", 10.0, 0.0)
            fail("zero volume must be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun languagePracticeUsesExplicitAcceptedAnswersOnly() {
        val item = LanguageExercise("en-1", "Translate hello", listOf("Hello", "hi"), "Greetings")
        assertTrue(OfflineLanguagePractice.grade(item, " HELLO! "))
        assertFalse(OfflineLanguagePractice.grade(item, "goodbye"))
    }

    @Test fun listeningPhraseValidatesLocaleAndLength() {
        assertEquals("ar-YE", OfflineListeningLesson.phrase("مرحبا", "ar-YE").localeTag)
        try { OfflineListeningLesson.phrase("مرحبا", "bad_tag!"); fail("invalid locale") }
        catch (_: IllegalArgumentException) { }
    }

    @Test fun examSummaryCalculatesWeightedScoreAndRejectsDuplicateIds() {
        val summary = OfflineExamScoring.summarize(listOf(
            ExamQuestionResult("q1", true, 2.0, 2.0),
            ExamQuestionResult("q2", false, 1.0, 3.0)
        ))
        assertEquals(2, summary.answered)
        assertEquals(75, summary.percentage)
        try {
            OfflineExamScoring.summarize(listOf(
                ExamQuestionResult("q", true, 1.0, 1.0),
                ExamQuestionResult("q", true, 1.0, 1.0)
            ))
            fail("duplicate ids must be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun reviewScheduleIsBoundedAndOverflowSafe() {
        assertEquals(7, OfflineReviewScheduler.next(2, 1000L).intervalDays)
        assertEquals(Long.MAX_VALUE, OfflineReviewScheduler.next(5, Long.MAX_VALUE - 1).dueAtEpochMillis)
    }

    @Test fun weeklyScheduleRejectsOverlappingOrOutOfDaySlots() {
        assertTrue(WeeklyStudySchedulePolicy.validate(listOf(
            WeeklyStudySlot(1, 480, 30, "a"),
            WeeklyStudySlot(1, 510, 45, "b")
        )))
        assertFalse(WeeklyStudySchedulePolicy.validate(listOf(
            WeeklyStudySlot(1, 480, 40, "a"),
            WeeklyStudySlot(1, 500, 30, "b")
        )))
        assertFalse(WeeklyStudySchedulePolicy.validate(listOf(WeeklyStudySlot(8, 10, 20, "x"))))
    }

    @Test fun offlineResourcesRequireMatchingScopeRightsAndDigest() {
        val bytes = "lesson".toByteArray()
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val record = OfflineResourceRecord("r1", "student-a", digest, bytes, true)
        assertTrue(OfflineResourceIntegrity.verify(record, "student-a"))
        assertFalse(OfflineResourceIntegrity.verify(record, "student-b"))
        assertFalse(OfflineResourceIntegrity.verify(record.copy(rightsGranted = false), "student-a"))
        assertFalse(OfflineResourceIntegrity.verify(record.copy(bytes = "changed".toByteArray()), "student-a"))
    }

    @Test fun paidFeaturesStayLockedWithoutVerifiedEntitlement() {
        assertFalse(LocalSubscriptionGate.canUnlockPaidFeatures(false))
        assertTrue(LocalSubscriptionGate.canUnlockPaidFeatures(true))
    }
}
