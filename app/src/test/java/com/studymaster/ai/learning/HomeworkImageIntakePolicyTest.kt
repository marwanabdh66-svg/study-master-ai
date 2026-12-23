package com.studymaster.ai.learning

import org.junit.Assert.*
import org.junit.Test

class HomeworkImageIntakePolicyTest {
    private fun image() = HomeworkImageDescriptor(
        "content://gallery/item/1", "image/jpeg", 1024, "student-a", "math", true
    )

    @Test fun acceptsPermittedImageForActiveStudent() {
        val result = HomeworkImageIntakePolicy.validate(image(), "student-a")
        assertTrue(result.accepted)
        assertEquals("image/jpeg", result.normalizedMimeType)
    }

    @Test fun rejectsImageFromAnotherStudent() {
        assertFalse(HomeworkImageIntakePolicy.validate(image(), "student-b").accepted)
    }

    @Test fun rejectsUnsupportedMimeAndOversizedFiles() {
        assertFalse(HomeworkImageIntakePolicy.validate(image().copy(mimeType = "application/pdf"), "student-a").accepted)
        assertFalse(HomeworkImageIntakePolicy.validate(
            image().copy(byteSize = HomeworkImageIntakePolicy.MAX_IMAGE_BYTES + 1), "student-a"
        ).accepted)
    }

    @Test fun rejectsMissingReadPermissionAndNonContentUris() {
        assertFalse(HomeworkImageIntakePolicy.validate(image().copy(hasReadPermission = false), "student-a").accepted)
        assertFalse(HomeworkImageIntakePolicy.validate(image().copy(contentUri = "file:///tmp/a.jpg"), "student-a").accepted)
    }
}
