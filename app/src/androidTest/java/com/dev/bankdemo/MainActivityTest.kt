package com.dev.bankdemo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class MainActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigateWelcomeToDashboardAndBack() {
        // Starts on WelcomeScreen
        composeTestRule.onNodeWithText("Welcome to BankDemo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Go to Dashboard").performClick()

        // Cached balance shows immediately on DashboardScreen
        composeTestRule.onNodeWithText("Savings Account").assertIsDisplayed()
        composeTestRule.onNodeWithText("₹1,24,500.00").assertIsDisplayed()

        // Navigate back to WelcomeScreen
        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText("Welcome to BankDemo").assertIsDisplayed()
    }
}