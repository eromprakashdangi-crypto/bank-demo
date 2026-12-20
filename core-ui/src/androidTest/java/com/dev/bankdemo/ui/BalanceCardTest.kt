package com.dev.bankdemo.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BalanceCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun balanceCard_displaysTitleBalanceAndTimestamp() {
        composeTestRule.setContent {
            BalanceCard(
                title = "Savings Account",
                balanceText = "₹1,24,500.00",
                lastUpdated = "Last updated at: 4:52 AM",
                isRefreshing = false
            )
        }

        composeTestRule.onNodeWithText("Savings Account").assertIsDisplayed()
        composeTestRule.onNodeWithText("₹1,24,500.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Last updated at: 4:52 AM").assertIsDisplayed()
    }

    @Test
    fun balanceCard_eyeIconTogglesBalanceVisibility() {
        composeTestRule.setContent {
            BalanceCard(
                title = "Savings Account",
                balanceText = "₹1,24,500.00"
            )
        }

        // Initially visible -> tap "Hide balance"
        composeTestRule.onNodeWithContentDescription("Hide balance").performClick()
        composeTestRule.onNodeWithText("₹••,•••.••").assertIsDisplayed()
        composeTestRule.onNodeWithText("₹1,24,500.00").assertDoesNotExist()

        // Tap "Show balance" -> balance returns
        composeTestRule.onNodeWithContentDescription("Show balance").performClick()
        composeTestRule.onNodeWithText("₹1,24,500.00").assertIsDisplayed()
    }

    @Test
    fun balanceCard_refreshClickTriggersCallback() {
        var refreshClicked = false

        composeTestRule.setContent {
            BalanceCard(
                title = "Savings Account",
                balanceText = "₹1,24,500.00",
                isRefreshing = false,
                onRefresh = { refreshClicked = true }
            )
        }

        composeTestRule.onNodeWithText("Refresh").performClick()
        assertTrue(refreshClicked)
    }

    @Test
    fun balanceCard_disablesRefreshButtonWhenRefreshing() {
        composeTestRule.setContent {
            BalanceCard(
                title = "Savings Account",
                balanceText = "₹1,24,500.00",
                isRefreshing = true
            )
        }

        composeTestRule.onNodeWithText("Refresh").assertIsNotEnabled()
    }
}