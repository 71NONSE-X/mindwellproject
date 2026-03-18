package com.example.mindwelllogin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class Case4AssessmentTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAssessmentFlow() {
        val email = "jinonseroy@gmail.com"
        val password = "200532jinonse"

        // 1. Wait for Login Screen or check if already logged in
        val isAtLogin = try {
            composeTestRule.waitUntil(15000) {
                composeTestRule.onAllNodesWithTag("login_button").fetchSemanticsNodes().isNotEmpty()
            }
            true
        } catch (e: Exception) {
            false
        }

        if (isAtLogin) {
            composeTestRule.onNodeWithTag("role_seeker").performClick()
            composeTestRule.onNodeWithTag("email_field").performTextInput(email)
            composeTestRule.onNodeWithTag("password_field").performTextInput(password)
            composeTestRule.onNodeWithTag("login_button").performClick()
        }

        // 2. Wait for Dashboard to load
        composeTestRule.waitUntil(30000) {
            composeTestRule.onAllNodesWithText("MIND HARMONY").fetchSemanticsNodes().isNotEmpty()
        }
        
        composeTestRule.waitForIdle()

        // 3. Scroll to and click Assessments
        composeTestRule.onNodeWithTag("dashboard_lazy_column")
            .performScrollToNode(hasTestTag("quick_action_assessments"))

        composeTestRule.onNodeWithTag("quick_action_assessments")
            .performClick()

        // 4. Select PHQ-9 Depression Test
        // Use a more robust search and explicit scroll
        composeTestRule.waitUntil(25000) {
            composeTestRule.onAllNodesWithText("PHQ-9", substring = true, ignoreCase = true).fetchSemanticsNodes().isNotEmpty()
        }
        
        // We try to click the node with the text PHQ-9. 
        // If it fails to click, we use a more direct gesture.
        composeTestRule.onNodeWithText("PHQ-9", substring = true, ignoreCase = true)
            .performClick()
        
        composeTestRule.waitForIdle()

        // 5. Answer all 9 questions with "NOT AT ALL"
        repeat(9) {
            composeTestRule.waitUntil(20000) {
                composeTestRule.onAllNodesWithText("NOT AT ALL", substring = true, ignoreCase = true).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithText("NOT AT ALL", substring = true, ignoreCase = true)
                .performClick()
            composeTestRule.waitForIdle()
        }

        // 6. Wait for result screen and click "RETURN TO PORTAL"
        composeTestRule.waitUntil(35000) {
            composeTestRule.onAllNodesWithText("RETURN TO PORTAL", substring = true, ignoreCase = true).fetchSemanticsNodes().isNotEmpty()
        }
        
        composeTestRule.onNodeWithText("RETURN TO PORTAL", substring = true, ignoreCase = true)
            .performScrollTo()
            .performClick()

        // 7. Verify successful return to Assessments screen
        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithText("ASSESSMENTS", substring = true, ignoreCase = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("ASSESSMENTS", substring = true, ignoreCase = true).assertIsDisplayed()

        println("-----------------------------------------")
        println("CASE 4: ASSESSMENT FLOW SUCCESSFULLY COMPLETED")
        println("-----------------------------------------")
    }
}
