package com.example.mindwelllogin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class Case2RegisterTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testRegisterSurfLogout() {
        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("go_to_register").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("role_seeker").performClick()

        composeTestRule.onNodeWithTag("go_to_register")
            .performScrollTo()
            .performClick()

        composeTestRule.waitUntil(30000) {
            composeTestRule.onAllNodesWithTag("reg_name_field").fetchSemanticsNodes().isNotEmpty()
        }

        val uniqueEmail = "test_${UUID.randomUUID().toString().take(5)}@mindwell.com"
        
        composeTestRule.onNodeWithTag("reg_name_field").performTextInput("Automated User")
        composeTestRule.onNodeWithTag("reg_age_field").performTextInput("25")
        
        composeTestRule.onNodeWithTag("reg_gender_dropdown").performClick()
        composeTestRule.onNodeWithTag("gender_option_Male").performClick()
        
        composeTestRule.onNodeWithTag("reg_occ_field").performTextInput("Tester")
        composeTestRule.onNodeWithTag("reg_email_field").performTextInput(uniqueEmail)
        composeTestRule.onNodeWithTag("reg_password_field").performTextInput("Password123!")

        // Close keyboard to ensure the submit button is not obscured
        Espresso.closeSoftKeyboard()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reg_submit_button")
            .performScrollTo()
            .performClick()

        composeTestRule.waitUntil(45000) {
            composeTestRule.onAllNodesWithText("MIND HARMONY").fetchSemanticsNodes().isNotEmpty()
        }
        
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_profile").performClick()

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("logout_button").fetchSemanticsNodes().isNotEmpty()
        }
        
        composeTestRule.onNodeWithTag("logout_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitUntil(20000) {
            composeTestRule.onAllNodesWithTag("login_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("login_button").assertIsDisplayed()

        println("-----------------------------------------")
        println("CASE 2: REGISTER SURF LOGOUT SUCCESSFULLY COMPLETED")
        println("-----------------------------------------")
    }
}
