package com.vladyslavpetrenko.financetracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int): String = composeRule.activity.getString(id)

    @Test
    fun emptyTransactionForm_showsValidationErrors() {
        composeRule.onNodeWithContentDescription(text(R.string.action_add_transaction)).performClick()

        composeRule.onNodeWithText(text(R.string.action_save)).performClick()

        composeRule.onNodeWithText(text(R.string.error_amount_required)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.error_category_required)).assertIsDisplayed()

        composeRule.onNodeWithText(text(R.string.label_amount)).performTextInput("abc")
        composeRule.onNodeWithText(text(R.string.action_save)).performClick()

        composeRule.onNodeWithText(text(R.string.error_amount_invalid)).assertIsDisplayed()
    }

    @Test
    fun bottomNavigation_switchesScreens() {
        composeRule.onNodeWithText(text(R.string.nav_categories)).performClick()
        composeRule.onNodeWithText(text(R.string.label_expense)).assertIsDisplayed()

        composeRule.onNodeWithText(text(R.string.nav_statistics)).performClick()
        composeRule.onNodeWithText(text(R.string.label_month_expenses)).assertIsDisplayed()
    }
}