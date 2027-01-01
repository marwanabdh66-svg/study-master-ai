package com.studymaster.ai

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntil
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SchoolOnboardingSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboardingShowsOnlySchoolStages() {
        composeRule.waitUntil(30_000) {
            composeRule.onAllNodesWithText("المرحلة الدراسية").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("المرحلة الدراسية").performClick()
        composeRule.onNodeWithText("المرحلة الأساسية").assertExists()
        composeRule.onNodeWithText("المرحلة الثانوية").assertExists()
        composeRule.onNodeWithText("المرحلة الجامعية").assertDoesNotExist()
    }
}
