package com.example.spendwise.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.spendwise.core.designsystem.theme.SpendWiseTheme
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsContentShowsDarkModeToggle() {
        composeRule.setContent {
            SpendWiseTheme {
                SettingsContent(
                    uiState = SettingsUiState(darkModeEnabled = true),
                    onCurrencySelected = {},
                    onDarkModeChanged = {},
                    onNotificationsChanged = {},
                    onDecreaseBudgetStartDay = {},
                    onIncreaseBudgetStartDay = {},
                    onResetDemoData = {},
                )
            }
        }

        composeRule.onNodeWithText("Dark mode").assertIsDisplayed()
        composeRule.onNodeWithText("Dark theme is active").assertIsDisplayed()
    }
}
