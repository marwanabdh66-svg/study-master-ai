package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyScheduleBlockEntityTest {
    private fun block() = StudyScheduleBlockEntity(
        studentScopeId = "student-a",
        blockId = "block-1",
        taskId = "task-1",
        title = "مراجعة الرياضيات",
        dayOfWeek = 2,
        startMinute = 480,
        endMinute = 525,
        isPartial = false,
        updatedAtEpochMillis = 1L
    )

    @Test fun validatesBoundedStudentScheduleBlocks() {
        assertTrue(block().isValid())
        assertFalse(block().copy(studentScopeId = "").isValid())
        assertFalse(block().copy(dayOfWeek = 8).isValid())
        assertFalse(block().copy(startMinute = 1400, endMinute = 1500).isValid())
        assertFalse(block().copy(endMinute = 470).isValid())
    }
}
