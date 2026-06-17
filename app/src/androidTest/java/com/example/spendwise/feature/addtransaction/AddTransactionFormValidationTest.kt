package com.example.spendwise.feature.addtransaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.spendwise.core.designsystem.theme.SpendWiseTheme
import com.example.spendwise.domain.model.TransactionType
import org.junit.Rule
import org.junit.Test

class AddTransactionFormValidationTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val validator = TransactionFormValidator()

    @Test
    fun emptyFormShowsRequiredValidationErrors() {
        composeRule.setContent {
            var state by remember { mutableStateOf(AddTransactionUiState()) }

            SpendWiseTheme {
                AddTransactionContent(
                    uiState = state,
                    onTitleChange = { state = state.copy(title = it, titleError = null) },
                    onAmountChange = { state = state.copy(amount = it, amountError = null) },
                    onTypeSelected = { state = state.copy(selectedType = it, selectedCategoryId = null) },
                    onCategorySelected = { state = state.copy(selectedCategoryId = it, categoryError = null) },
                    onAccountSelected = { state = state.copy(selectedAccountId = it, accountError = null) },
                    onDateSelected = { state = state.copy(selectedDate = it) },
                    onNoteChange = { state = state.copy(note = it) },
                    onSaveClick = {
                        val result = validator.validate(state)
                        state = state.copy(
                            titleError = result.titleError,
                            amountError = result.amountError,
                            categoryError = result.categoryError,
                            accountError = result.accountError,
                        )
                    },
                )
            }
        }

        composeRule.onNodeWithTag("save_transaction_button")
            .performScrollTo()
            .performClick()

        composeRule.onNodeWithText("Enter a title").assertIsDisplayed()
        composeRule.onNodeWithText("Enter an amount").assertIsDisplayed()
        composeRule.onNodeWithText("Choose a category").assertIsDisplayed()
        composeRule.onNodeWithText("Choose an account").assertIsDisplayed()
    }

    @Test
    fun invalidAmountShowsAmountValidationError() {
        composeRule.setContent {
            var state by remember {
                mutableStateOf(
                    AddTransactionUiState(
                        title = "Coffee",
                        amount = "abc",
                        selectedType = TransactionType.EXPENSE,
                        selectedCategoryId = "cat-food",
                        selectedAccountId = "acct-cash",
                        categories = listOf(
                            TransactionFormOptionUiModel(
                                id = "cat-food",
                                label = "Food",
                                type = TransactionType.EXPENSE,
                            ),
                        ),
                        accounts = listOf(
                            TransactionFormOptionUiModel(
                                id = "acct-cash",
                                label = "Cash",
                            ),
                        ),
                    ),
                )
            }

            SpendWiseTheme {
                AddTransactionContent(
                    uiState = state,
                    onTitleChange = { state = state.copy(title = it, titleError = null) },
                    onAmountChange = { state = state.copy(amount = it, amountError = null) },
                    onTypeSelected = { state = state.copy(selectedType = it, selectedCategoryId = null) },
                    onCategorySelected = { state = state.copy(selectedCategoryId = it, categoryError = null) },
                    onAccountSelected = { state = state.copy(selectedAccountId = it, accountError = null) },
                    onDateSelected = { state = state.copy(selectedDate = it) },
                    onNoteChange = { state = state.copy(note = it) },
                    onSaveClick = {
                        val result = validator.validate(state)
                        state = state.copy(
                            titleError = result.titleError,
                            amountError = result.amountError,
                            categoryError = result.categoryError,
                            accountError = result.accountError,
                        )
                    },
                )
            }
        }

        composeRule.onNodeWithTag("save_transaction_button")
            .performScrollTo()
            .performClick()

        composeRule.onNodeWithText("Enter a valid amount").assertIsDisplayed()
    }
}
