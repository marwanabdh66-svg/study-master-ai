package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Test

class StudentProfileBackupCodecTest {
    private val sample = StudentStudyProfile(
        studentName = "طالب\tتجريبي", studentAge = "20", educationTrack = "جامعي",
        region = "صنعاء", schoolSystem = "صنعاء", institutionId = "ye-univ-sanaa",
        institutionName = "جامعة صنعاء", college = "كلية العلوم",
        department = "قسم الكيمياء", program = "الكيمياء", level = "الثاني",
        semester = "الفصل الأول", academicYear = "2026/2027",
        companionExperience = 120, studentId = "student-123",
        profileUpdatedAtEpochMillis = 1_765_000_000_000L,
        companionGender = "male"
    )

    @Test fun encryptedBackupRoundTripsArabicAndEscapedText() {
        val backup = StudentProfileBackupCodec.encode(sample, "my-safe-passphrase".toCharArray())
        assertEquals("STUDY_MASTER_AI_ENCRYPTED_PROFILE_V2", backup.substringBefore('\n'))
        assertNotEquals(true, backup.contains("جامعة صنعاء"))
        assertEquals(sample, StudentProfileBackupCodec.decode(backup, "my-safe-passphrase".toCharArray()))
    }

    @Test fun wrongPasswordAndTamperingAreRejected() {
        val backup = StudentProfileBackupCodec.encode(sample, "my-safe-passphrase".toCharArray())
        assertNull(StudentProfileBackupCodec.decode(backup, "wrong-password".toCharArray()))
        val lines = backup.split('\n').toMutableList()
        lines[3] = lines[3].dropLast(4) + "AAAA"
        assertNull(StudentProfileBackupCodec.decode(lines.joinToString("\n"), "my-safe-passphrase".toCharArray()))
    }

    @Test fun legacyPlaintextAndUnsupportedFormatsAreRejected() {
        assertNull(StudentProfileBackupCodec.decode("", "my-safe-passphrase".toCharArray()))
        assertNull(StudentProfileBackupCodec.decode("OTHER_FORMAT\nfield", "my-safe-passphrase".toCharArray()))
        assertNull(StudentProfileBackupCodec.decode("STUDY_MASTER_AI_PROFILE_V1\nprivate-data", "my-safe-passphrase".toCharArray()))
    }

    @Test fun shortPasswordsAreRejectedAndCleared() {
        val shortPassphrase = "short".toCharArray()
        try {
            StudentProfileBackupCodec.encode(sample, shortPassphrase)
            throw AssertionError("Expected short password rejection")
        } catch (_: IllegalArgumentException) { }
        assertEquals('\\u0000', shortPassphrase.first())
    }

    @Test fun encryptionAndDecryptionClearMutablePassphraseArrays() {
        val encodePassword = "my-safe-passphrase".toCharArray()
        val backup = StudentProfileBackupCodec.encode(sample, encodePassword)
        assertEquals('\\u0000', encodePassword.first())

        val decodePassword = "my-safe-passphrase".toCharArray()
        assertEquals(sample, StudentProfileBackupCodec.decode(backup, decodePassword))
        assertEquals('\\u0000', decodePassword.first())
    }
}
