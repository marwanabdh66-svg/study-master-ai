package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentSyncLedgerValidatorTest {
    private fun validChange() = StudentSyncChangeEntity(
        changeId = "change-1",
        studentScopeId = "student-a",
        revision = 1L,
        entityType = "study_task",
        entityId = "task-1",
        operation = "UPSERT",
        payloadDigest = "a".repeat(64),
        createdAtEpochMillis = 1_700_000_000_000L
    )

    @Test
    fun acceptsValidMetadataOnlyChange() {
        assertNull(StudentSyncLedgerValidator.validate(validChange()))
    }

    @Test
    fun rejectsBlankStudentScope() {
        assertEquals(
            "نطاق الطالب مطلوب",
            StudentSyncLedgerValidator.validate(validChange().copy(studentScopeId = " "))
        )
    }

    @Test
    fun rejectsNonPositiveRevision() {
        assertEquals(
            "إصدار التغيير غير صالح",
            StudentSyncLedgerValidator.validate(validChange().copy(revision = 0L))
        )
    }

    @Test
    fun rejectsUnsupportedEntityType() {
        assertEquals(
            "نوع السجل غير مدعوم",
            StudentSyncLedgerValidator.validate(validChange().copy(entityType = "unknown_table"))
        )
    }

    @Test
    fun rejectsUnsupportedOperation() {
        assertEquals(
            "نوع العملية غير مدعوم",
            StudentSyncLedgerValidator.validate(validChange().copy(operation = "EXECUTE"))
        )
    }

    @Test
    fun rejectsMalformedDigest() {
        assertEquals(
            "بصمة المحتوى غير صالحة",
            StudentSyncLedgerValidator.validate(validChange().copy(payloadDigest = "not-a-sha"))
        )
    }

    @Test
    fun rejectsUnsafeEntityIdentifier() {
        assertEquals(
            "معرف السجل غير صالح",
            StudentSyncLedgerValidator.validate(validChange().copy(entityId = "../private"))
        )
    }

    @Test
    fun rejectsUnknownDeliveryState() {
        assertEquals(
            "حالة المزامنة غير صالحة",
            StudentSyncLedgerValidator.validateDelivery("DONE", 0)
        )
    }

    @Test
    fun rejectsNegativeDeliveryRetryCount() {
        assertEquals(
            "عدد المحاولات غير صالح",
            StudentSyncLedgerValidator.validateDelivery("FAILED", -1)
        )
    }

    @Test
    fun deliveryTransitionsAllowRetryAndUploadProgression() {
        assertTrue(StudentSyncDeliveryTransitions.allows("PENDING", "UPLOADING"))
        assertTrue(StudentSyncDeliveryTransitions.allows("FAILED", "PENDING"))
        assertTrue(StudentSyncDeliveryTransitions.allows("UPLOADING", "FAILED"))
    }

    @Test
    fun deliveryTransitionsRejectInvalidAndDirectSyncedState() {
        assertFalse(StudentSyncDeliveryTransitions.allows("PENDING", "SYNCED"))
        assertFalse(StudentSyncDeliveryTransitions.allows("SYNCED", "PENDING"))
        assertFalse(StudentSyncDeliveryTransitions.allows("CONFLICT", "UPLOADING"))
    }

    @Test
    fun revisionCursorIsMonotonicAndRecoversFromOutbox() {
        assertEquals(6L, StudentSyncRevision.next(5L, 4L))
        assertEquals(9L, StudentSyncRevision.next(3L, 8L))
    }

    @Test
    fun revisionCursorRejectsOverflowAndNegativeValues() {
        assertTrue(runCatching { StudentSyncRevision.next(Long.MAX_VALUE, 0L) }.isFailure)
        assertTrue(runCatching { StudentSyncRevision.next(-1L, 0L) }.isFailure)
    }

    @Test
    fun rejectsNegativeRetryCount() {
        assertEquals(
            "عدد المحاولات غير صالح",
            StudentSyncLedgerValidator.validate(validChange().copy(retryCount = -1))
        )
    }
}
