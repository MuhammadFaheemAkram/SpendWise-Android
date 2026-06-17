package com.example.spendwise.feature.accounts

import com.example.spendwise.domain.model.AccountType

data class AccountsUiState(
    val isLoading: Boolean = true,
    val accounts: List<AccountUiModel> = emptyList(),
    val totalBalance: String = "$0.00",
    val formState: AccountFormUiState = AccountFormUiState(),
    val errorMessage: String? = null,
)

data class AccountUiModel(
    val id: String,
    val name: String,
    val type: AccountType,
    val startingBalance: String,
    val calculatedBalance: String,
    val income: String,
    val expenses: String,
)

data class AccountFormUiState(
    val isVisible: Boolean = false,
    val accountId: String? = null,
    val name: String = "",
    val type: AccountType = AccountType.CASH,
    val startingBalance: String = "",
    val nameError: String? = null,
    val balanceError: String? = null,
    val isSaving: Boolean = false,
) {
    val isEditing: Boolean
        get() = accountId != null
}

sealed interface AccountsEffect {
    data class ShowSnackbar(val message: String) : AccountsEffect
}
