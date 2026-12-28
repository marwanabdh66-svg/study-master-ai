package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationDeliveryPolicyTest {
    @Test
    fun allowsDeliveryOnlyWhenGlobalAndSystemPermissionsAreEnabledForActiveStudent() {
        assertTrue(
            NotificationDeliveryPolicy.canDeliver(
                globallyEnabled = true,
                systemPermissionGranted = true,
                activeStudentId = "student-a",
                requestedStudentId = "student-a"
            )
        )
    }

    @Test
    fun blocksEveryChannelWhenGlobalSwitchIsOff() {
        assertFalse(
            NotificationDeliveryPolicy.canDeliver(
                globallyEnabled = false,
                systemPermissionGranted = true,
                activeStudentId = "student-a",
                requestedStudentId = "student-a"
            )
        )
    }

    @Test
    fun blocksDeliveryWhenAndroidPermissionIsDenied() {
        assertFalse(
            NotificationDeliveryPolicy.canDeliver(
                globallyEnabled = true,
                systemPermissionGranted = false,
                activeStudentId = "student-a",
                requestedStudentId = "student-a"
            )
        )
    }

    @Test
    fun blocksNotificationsBelongingToAnotherStudentProfile() {
        assertFalse(
            NotificationDeliveryPolicy.canDeliver(
                globallyEnabled = true,
                systemPermissionGranted = true,
                activeStudentId = "student-b",
                requestedStudentId = "student-a"
            )
        )
    }

    @Test
    fun blocksNotificationsWithoutAnActiveOrRequestedStudent() {
        assertFalse(
            NotificationDeliveryPolicy.canDeliver(
                globallyEnabled = true,
                systemPermissionGranted = true,
                activeStudentId = "",
                requestedStudentId = "student-a"
            )
        )
        assertFalse(
            NotificationDeliveryPolicy.canDeliver(
                globallyEnabled = true,
                systemPermissionGranted = true,
                activeStudentId = "student-a",
                requestedStudentId = ""
            )
        )
    }
}
