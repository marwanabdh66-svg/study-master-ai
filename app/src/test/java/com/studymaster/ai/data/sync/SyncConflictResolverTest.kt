package com.studymaster.ai.data.sync

import org.junit.Assert.assertEquals
import org.junit.Test

class SyncConflictResolverTest {
    @Test
    fun localOnlyRecordIsUploaded() {
        val result = SyncConflictResolver.decide(
            SyncVersion("profile", 1, null, 100, null, null)
        )
        assertEquals(SyncDecision.UPLOAD_LOCAL, result)
    }

    @Test
    fun simultaneousEditsRequireManualReview() {
        val result = SyncConflictResolver.decide(
            SyncVersion("profile", 2, 3, 300, 400, 200)
        )
        assertEquals(SyncDecision.MANUAL_CONFLICT_REVIEW, result)
    }

    @Test
    fun unchangedRecordRemainsSynchronized() {
        val result = SyncConflictResolver.decide(
            SyncVersion("profile", 2, 2, 100, 150, 200)
        )
        assertEquals(SyncDecision.ALREADY_SYNCHRONIZED, result)
    }
}
