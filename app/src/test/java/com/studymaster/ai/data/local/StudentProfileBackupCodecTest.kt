package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StudentProfileBackupCodecTest {
    private val sample = StudentStudyProfile(
        studentName = "طالب\tتجريبي",
        studentAge = "20",
        educationTrack = "جامعي",
        region = "صنعاء",
        schoolSystem = "صنعاء",
        institutionId = "ye-univ-sanaa",
        institutionName = "جامعة صنعاء",
        college = "كلية العلوم",
        department = "قسم الكيمياء",
        program = "الكيمياء",
        level = "الثاني",
        semester = "الفصل الأول",
        academicYear = "2026/2027",
        companionExperience = 120,
        studentId = "student-123",
        profileUpdatedAtEpochMillis = 1_765_000_000_000L
    )

    @Test
    fun backupRoundTripsAllProfileFieldsAndEscapedText() {
        val restored = StudentProfileBackupCodec.decode(
            StudentProfileBackupCodec.encode(sample)
        )
        assertEquals(sample, restored)
    }

    @Test
    fun malformedOrUnsupportedBackupIsRejected() {
        assertNull(StudentProfileBackupCodec.decode(""))
        assertNull(StudentProfileBackupCodec.decode("OTHER_FORMAT\\nfield"))
        assertNull(StudentProfileBackupCodec.decode("STUDY_MASTER_AI_PROFILE_V1\\nonly-one"))
        assertNull(StudentProfileBackupCodec.decode(
            "STUDY_MASTER_AI_PROFILE_V1\\n" + List(18) { "%ZZ" }.joinToString("\\t")
        ))
    }

    @Test
    fun backupWithInvalidCountersOrMissingIdentityIsRejected() {
        val encoded = StudentProfileBackupCodec.encode(sample)
        val fields = encoded.substringAfter('\\n').split('\\t').toMutableList()
        fields[15] = "-1"
        assertNull(StudentProfileBackupCodec.decode("STUDY_MASTER_AI_PROFILE_V1\\n" + fields.joinToString("\\t")))
        fields[15] = "120"
        fields[16] = ""
        assertNull(StudentProfileBackupCodec.decode("STUDY_MASTER_AI_PROFILE_V1\\n" + fields.joinToString("\\t")))
    }
}
