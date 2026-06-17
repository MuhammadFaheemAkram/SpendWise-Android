package com.example.spendwise.feature.addtransaction

import com.example.spendwise.domain.model.TransactionType

data class AddTransactionUiState(
    val title: String = "",
    val amount: String = "",
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val selectedCategoryId: String? = null,
    val selectedAccountId: String? = null,
    val selectedDate: Long = System.currentTimeMillis(),
    val note: String = "",
    val categories: List<TransactionFormOptionUiModel> = emptyList(),
    val accounts: List<TransactionFormOptionUiModel> = emptyList(),
    val titleError: String? = null,
    val amountError: String? = null,
    val categoryError: String? = null,
    val accountError: String? = null,
    val isSaving: Boolean = false,
) {
    val selectedCategories: List<TransactionFormOptionUiModel>
        get() = categories.filter { it.type == selectedType }
}

data class TransactionFormOptionUiModel(
    val id: String,
    val label: String,
    val type: TransactionType? = null,
)

data class TransactionFormValidationResult(
    val titleError: String? = null,
    val amountError: String? = null,
    val categoryError: String? = null,
    val accountError: String? = null,
) {
    val isValid: Boolean
        get() = titleError == null &&
            amountError == null &&
            categoryError == null &&
            accountError == null
}

sealed interface AddTransactionEffect {
    data object NavigateBack : AddTransactionEffect
    data class ShowSnackbar(val message: String) : AddTransactionEffect
}
