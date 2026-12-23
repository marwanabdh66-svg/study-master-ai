package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class StudentSyncPolicyTest {
    @Test
    fun localOnlyNeverClaimsCloudSync() {
        val snapshot = StudentSyncSnapshot(
            studentScopeId = "student-a",
            localRevision = 4,
            remoteRevision = 99,
            mode = StudentSyncMode.LOCAL_ONLY,
            status = StudentSyncStatus.SYNCED
        )
        assertEquals(StudentSyncDecision.KeepLocalOnly, StudentSyncPolicy.decide(snapshot))
        assertEquals(
            StudentSyncStatus.WAITING_FOR_BACKEND,
            StudentSyncPolicy.visibleStatus(StudentSyncMode.LOCAL_ONLY, StudentSyncStatus.SYNCED)
        )
    }

    @Test
    fun configuredBackendWithoutRemoteRevisionUploadsLocal() {
        assertEquals(
            StudentSyncDecision.UploadLocal,
            StudentSyncPolicy.decide(
                StudentSyncSnapshot("student-a", 2, mode = StudentSyncMode.REMOTE_CONFIGURED)
            )
        )
    }

    @Test
    fun newerLocalRevisionUploads() {
        assertEquals(
            StudentSyncDecision.UploadLocal,
            StudentSyncPolicy.decide(StudentSyncSnapshot("student-a", 5, 3, StudentSyncMode.REMOTE_CONFIGURED))
        )
    }

    @Test
    fun newerRemoteRevisionDownloads() {
        assertEquals(
            StudentSyncDecision.DownloadRemote,
            StudentSyncPolicy.decide(StudentSyncSnapshot("student-a", 3, 5, StudentSyncMode.REMOTE_CONFIGURED))
        )
    }

    @Test
    fun equalRevisionsRequireExplicitConflictResolution() {
        assertEquals(
            StudentSyncDecision.ResolveConflict,
            StudentSyncPolicy.decide(StudentSyncSnapshot("student-a", 5, 5, StudentSyncMode.REMOTE_CONFIGURED))
        )
    }

    @Test
    fun blankStudentScopeIsRejected() {
        assertEquals(
            StudentSyncDecision.Reject("معرف ملف الطالب غير صالح"),
            StudentSyncPolicy.decide(StudentSyncSnapshot(" ", 1))
        )
    }

    @Test
    fun negativeRevisionIsRejected() {
        assertEquals(
            StudentSyncDecision.Reject("رقم إصدار المزامنة غير صالح"),
            StudentSyncPolicy.decide(StudentSyncSnapshot("student-a", -1))
        )
    }
}
