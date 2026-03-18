package com.example.mindwelllogin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import org.junit.Rule
import org.junit.Test

class Case3JournalTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testJournalingFeature() {
        val email = "jinonseroy@gmail.com"
        val password = "200532jinonse"

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("role_seeker").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("role_seeker").performClick()

        composeTestRule.onNodeWithTag("email_field").performTextInput(email)
        composeTestRule.onNodeWithTag("password_field").performTextInput(password)
        composeTestRule.onNodeWithTag("login_button").performClick()

        composeTestRule.waitUntil(30000) {
            composeTestRule.onAllNodesWithText("MIND HARMONY").fetchSemanticsNodes().isNotEmpty()
        }
        
        composeTestRule.onNodeWithTag("bottom_nav_journal_history").performClick()

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("add_journal_fab").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("add_journal_fab").performClick()

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("journal_input_field").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("journal_input_field").performTextInput("Automated test for emotional resonance.")
        
        // Close keyboard to ensure the submit button is not obscured
        Espresso.closeSoftKeyboard()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("mood_item_HAPPY").performClick()
        
        composeTestRule.onNodeWithTag("save_journal_button")
            .performScrollTo()
            .performClick()

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithText("REFLECTIONS").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("REFLECTIONS").assertIsDisplayed()

        println("-----------------------------------------")
        println("CASE 3: JOURNALING FEATURE SUCCESSFULLY COMPLETED")
        println("-----------------------------------------")
    }
}
