package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ResourceDownloadWorkTest {
    @Test
    fun workKeyIsStableForOneRecordAndStudentScope() {
        val first = ResourceDownloadWork.workKey(42L, "student-scope-a")
        val repeated = ResourceDownloadWork.workKey(42L, "student-scope-a")
        assertEquals(first, repeated)
        assertFalse(first.contains("student-scope-a"))
    }

    @Test
    fun workKeySeparatesRecordsAndStudentProfiles() {
        val first = ResourceDownloadWork.workKey(42L, "student-scope-a")
        assertNotEquals(first, ResourceDownloadWork.workKey(43L, "student-scope-a"))
        assertNotEquals(first, ResourceDownloadWork.workKey(42L, "student-scope-b"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidRecordIdentity() {
        ResourceDownloadWork.workKey(0L, "student-scope-a")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankStudentScope() {
        ResourceDownloadWork.workKey(42L, " ")
    }
}
