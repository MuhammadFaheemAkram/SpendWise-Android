package com.example.spendwise.feature.transactiondetail

import com.example.spendwise.feature.addtransaction.AddTransactionUiState

data class TransactionDetailUiState(
    val isLoading: Boolean = true,
    val transaction: TransactionDetailUiModel? = null,
    val formState: AddTransactionUiState = AddTransactionUiState(),
    val isEditMode: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
)

data class TransactionDetailUiModel(
    val id: String,
    val title: String,
    val amount: String,
    val type: String,
    val categoryName: String,
    val accountName: String,
    val date: String,
    val note: String,
    val createdAt: String,
    val updatedAt: String,
)

sealed interface TransactionDetailEffect {
    data object NavigateBack : TransactionDetailEffect
    data class ShowSnackbar(val message: String) : TransactionDetailEffect
}
