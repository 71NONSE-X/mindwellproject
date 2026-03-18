package com.example.mindwelllogin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class Case1LoginTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testLoginSurfLogout() {
        val email = "jinonseroy@gmail.com"
        val password = "200532jinonse"

        // 1. Wait for the Login Screen
        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("role_seeker").fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Select the correct role
        composeTestRule.onNodeWithTag("role_seeker").performClick()

        // 3. Login
        composeTestRule.onNodeWithTag("email_field").performTextInput(email)
        composeTestRule.onNodeWithTag("password_field").performTextInput(password)
        composeTestRule.onNodeWithTag("login_button").performClick()

        // 4. SURF: Wait for dashboard to load
        composeTestRule.waitUntil(30000) {
            composeTestRule.onAllNodesWithText("MIND HARMONY").fetchSemanticsNodes().isNotEmpty()
        }
        
        // Ensure UI is stable
        composeTestRule.waitForIdle()

        // 5. LOGOUT: Navigate to Profile via bottom bar tag
        // Using the new tag added to MainActivity
        composeTestRule.onNodeWithTag("bottom_nav_profile").performClick()

        // 6. Wait for the Profile screen and the logout button
        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("logout_button").fetchSemanticsNodes().isNotEmpty()
        }
        
        // Fix: Scroll to the button first as it might be off-screen in the scrollable column
        composeTestRule.onNodeWithTag("logout_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        // 7. Verify we are back at the Login screen
        composeTestRule.waitUntil(10000) {
            composeTestRule.onAllNodesWithTag("login_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("login_button").assertIsDisplayed()

        println("-----------------------------------------")
        println("CASE 1: LOGIN SURF LOGOUT SUCCESSFULLY COMPLETED")
        println("-----------------------------------------")
    }
}
