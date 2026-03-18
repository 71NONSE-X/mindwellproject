package com.example.mindwelllogin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class Case5VisualizationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testVisualizationFeature() {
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

        // 3. Go to Journal Energy Map
        composeTestRule.onNodeWithTag("bottom_nav_journal_history").performClick()

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("tab_energy_map").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("tab_energy_map").performClick()
        
        // 4. Verify Resonance insight or Chart
        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithText("EMOTIONAL RESONANCE", substring = true, ignoreCase = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("EMOTIONAL RESONANCE", substring = true, ignoreCase = true).assertIsDisplayed()

        println("-----------------------------------------")
        println("CASE 5: VISUALIZATION FEATURE SUCCESSFULLY COMPLETED")
        println("-----------------------------------------")
    }
}
