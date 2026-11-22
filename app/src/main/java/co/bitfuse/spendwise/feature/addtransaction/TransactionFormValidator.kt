package co.bitfuse.spendwise.feature.addtransaction

import co.bitfuse.spendwise.domain.model.toAmountOrNull
import javax.inject.Inject

class TransactionFormValidator @Inject constructor() {
    fun validate(state: AddTransactionUiState): TransactionFormValidationResult =
        TransactionFormValidationResult(
            titleError = validateTitle(state.title),
            amountError = validateAmount(state.amount),
            categoryError = if (state.selectedCategoryId == null) "Choose a category" else null,
            accountError = if (state.selectedAccountId == null) "Choose an account" else null,
        )

    private fun validateTitle(title: String): String? = when {
        title.isBlank() -> "Enter a title"
        title.trim().length < 2 -> "Title is too short"
        else -> null
    }

    private fun validateAmount(amount: String): String? {
        val parsed = amount.toAmountOrNull()
        return when {
            amount.isBlank() -> "Enter an amount"
            parsed == null -> "Enter a valid amount"
            parsed.signum() <= 0 -> "Amount must be greater than zero"
            else -> null
        }
    }
}
