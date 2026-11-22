package co.bitfuse.spendwise.feature.recurring

import java.math.BigDecimal

import co.bitfuse.spendwise.domain.model.RecurrenceFrequency
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.feature.addtransaction.TransactionFormOptionUiModel

data class RecurringUiState(
    val isLoading: Boolean = true,
    val recurringTransactions: List<RecurringItemUiModel> = emptyList(),
    val formState: RecurringFormUiState = RecurringFormUiState(),
    val categoryOptions: List<TransactionFormOptionUiModel> = emptyList(),
    val accountOptions: List<TransactionFormOptionUiModel> = emptyList(),
    val errorMessage: String? = null,
)

data class RecurringItemUiModel(
    val id: String,
    val title: String,
    val amount: String,
    val amountValue: BigDecimal, // exact: it's used to rebuild Money when toggling
    val type: TransactionType,
    val categoryId: String,
    val categoryName: String,
    val accountId: String,
    val accountName: String,
    val frequency: RecurrenceFrequency,
    val nextRunDate: String,
    val isEnabled: Boolean,
)

data class RecurringFormUiState(
    val isVisible: Boolean = false,
    val recurringId: String? = null,
    val title: String = "",
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryId: String? = null,
    val accountId: String? = null,
    val frequency: RecurrenceFrequency = RecurrenceFrequency.MONTHLY,
    val isEnabled: Boolean = true,
    val titleError: String? = null,
    val amountError: String? = null,
    val categoryError: String? = null,
    val accountError: String? = null,
    val isSaving: Boolean = false,
) {
    val isEditing: Boolean
        get() = recurringId != null
}

sealed interface RecurringEffect {
    data class ShowSnackbar(val message: String) : RecurringEffect
}
