package com.example.spendwise.feature.addtransaction

import com.example.spendwise.domain.model.TransactionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionFormValidatorTest {
    private val validator = TransactionFormValidator()

    @Test
    fun validate_returnsErrorsForEmptyRequiredFields() {
        val result = validator.validate(AddTransactionUiState())

        assertFalse(result.isValid)
        assertTrue(result.titleError != null)
        assertTrue(result.amountError != null)
        assertTrue(result.categoryError != null)
        assertTrue(result.accountError != null)
    }

    @Test
    fun validate_acceptsCompleteTransactionForm() {
        val result = validator.validate(
            AddTransactionUiState(
                title = "Coffee",
                amount = "4.50",
                selectedType = TransactionType.EXPENSE,
                selectedCategoryId = "cat-food",
                selectedAccountId = "acct-cash",
            ),
        )

        assertTrue(result.isValid)
    }
}
