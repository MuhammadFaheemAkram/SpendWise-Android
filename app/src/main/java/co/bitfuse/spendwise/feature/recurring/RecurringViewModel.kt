package co.bitfuse.spendwise.feature.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.RecurrenceFrequency
import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.usecase.account.ObserveAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.account.RefreshAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.category.RefreshCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.recurring.AddRecurringTransactionUseCase
import co.bitfuse.spendwise.domain.usecase.recurring.DeleteRecurringTransactionUseCase
import co.bitfuse.spendwise.domain.usecase.recurring.ObserveRecurringTransactionsUseCase
import co.bitfuse.spendwise.domain.usecase.recurring.RefreshRecurringTransactionsUseCase
import co.bitfuse.spendwise.domain.usecase.recurring.UpdateRecurringTransactionUseCase
import co.bitfuse.spendwise.feature.addtransaction.toFormOption
import co.bitfuse.spendwise.feature.addtransaction.toPlainAmountText
import co.bitfuse.spendwise.feature.dashboard.format
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import co.bitfuse.spendwise.domain.model.toAmountOrNull

@HiltViewModel
class RecurringViewModel @Inject constructor(
    observeRecurringTransactionsUseCase: ObserveRecurringTransactionsUseCase,
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    observeAccountsUseCase: ObserveAccountsUseCase,
    private val refreshRecurringTransactionsUseCase: RefreshRecurringTransactionsUseCase,
    private val refreshCategoriesUseCase: RefreshCategoriesUseCase,
    private val refreshAccountsUseCase: RefreshAccountsUseCase,
    private val addRecurringTransactionUseCase: AddRecurringTransactionUseCase,
    private val updateRecurringTransactionUseCase: UpdateRecurringTransactionUseCase,
    private val deleteRecurringTransactionUseCase: DeleteRecurringTransactionUseCase,
) : ViewModel() {
    private val formState = MutableStateFlow(RecurringFormUiState())
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<RecurringEffect>(Channel.BUFFERED)
    private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.US)

    val uiState = combine(
        observeRecurringTransactionsUseCase(),
        observeCategoriesUseCase(),
        observeAccountsUseCase(),
        formState,
        errorMessage,
    ) { recurring, categories, accounts, form, error ->
        val categoryById = categories.associateBy { it.id }
        val accountById = accounts.associateBy { it.id }
        RecurringUiState(
            isLoading = false,
            recurringTransactions = recurring.map {
                RecurringItemUiModel(
                    id = it.id,
                    title = it.title,
                    amount = it.amount.format(),
                    amountValue = it.amount.amount,
                    type = it.type,
                    categoryId = it.categoryId,
                    categoryName = categoryById[it.categoryId]?.name ?: "Uncategorized",
                    accountId = it.accountId,
                    accountName = accountById[it.accountId]?.name ?: "Unknown account",
                    frequency = it.frequency,
                    nextRunDate = dateFormatter.format(Date(it.nextRunDate)),
                    isEnabled = it.isEnabled,
                )
            },
            formState = form,
            categoryOptions = categories.map { it.toFormOption() },
            accountOptions = accounts.map { it.toFormOption() },
            errorMessage = error,
        )
    }
        .catch { throwable ->
            emit(RecurringUiState(isLoading = false, errorMessage = throwable.message ?: "Unable to load recurring transactions."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecurringUiState())

    val effects = effectChannel.receiveAsFlow()

    init {
        refreshData()
    }

    fun startCreateRecurring() {
        formState.update { RecurringFormUiState(isVisible = true) }
    }

    fun startEditRecurring(item: RecurringItemUiModel) {
        val existing = uiState.value.recurringTransactions.firstOrNull { it.id == item.id } ?: item
        formState.update {
            RecurringFormUiState(
                isVisible = true,
                recurringId = existing.id,
                title = existing.title,
                amount = existing.amountValue.toPlainAmountText(),
                type = existing.type,
                categoryId = existing.categoryId,
                accountId = existing.accountId,
                frequency = existing.frequency,
                isEnabled = existing.isEnabled,
            )
        }
    }

    fun dismissForm() {
        formState.update { RecurringFormUiState() }
    }

    fun updateTitle(title: String) = formState.update { it.copy(title = title, titleError = null) }
    fun updateAmount(amount: String) = formState.update { it.copy(amount = amount, amountError = null) }
    fun selectType(type: TransactionType) = formState.update { it.copy(type = type, categoryId = null) }
    fun selectCategory(categoryId: String) = formState.update { it.copy(categoryId = categoryId, categoryError = null) }
    fun selectAccount(accountId: String) = formState.update { it.copy(accountId = accountId, accountError = null) }
    fun selectFrequency(frequency: RecurrenceFrequency) = formState.update { it.copy(frequency = frequency) }
    fun setEnabled(enabled: Boolean) = formState.update { it.copy(isEnabled = enabled) }

    fun saveRecurring() {
        viewModelScope.launch {
            val state = formState.value
            val amount = state.amount.toAmountOrNull()
            val titleError = if (state.title.isBlank()) "Enter a title" else null
            val amountError = when {
                state.amount.isBlank() -> "Enter an amount"
                amount == null -> "Enter a valid amount"
                amount.signum() <= 0 -> "Amount must be greater than zero"
                else -> null
            }
            val categoryError = if (state.categoryId == null) "Choose a category" else null
            val accountError = if (state.accountId == null) "Choose an account" else null

            if (titleError != null || amountError != null || categoryError != null || accountError != null) {
                formState.update {
                    it.copy(
                        titleError = titleError,
                        amountError = amountError,
                        categoryError = categoryError,
                        accountError = accountError,
                    )
                }
                return@launch
            }

            formState.update { it.copy(isSaving = true) }
            val now = System.currentTimeMillis()
            val recurring = RecurringTransaction(
                id = state.recurringId ?: UUID.randomUUID().toString(),
                title = state.title.trim(),
                amount = Money(requireNotNull(amount), "USD"),
                type = state.type,
                categoryId = requireNotNull(state.categoryId),
                accountId = requireNotNull(state.accountId),
                frequency = state.frequency,
                nextRunDate = state.frequency.nextRunDate(),
                note = null,
                isEnabled = state.isEnabled,
                createdAt = now,
                updatedAt = now,
            )
            runCatching {
                if (state.isEditing) updateRecurringTransactionUseCase(recurring) else addRecurringTransactionUseCase(recurring)
            }.onSuccess {
                effectChannel.send(RecurringEffect.ShowSnackbar(if (state.isEditing) "Recurring transaction updated" else "Recurring transaction created"))
                formState.update { RecurringFormUiState() }
            }.onFailure { throwable ->
                effectChannel.send(RecurringEffect.ShowSnackbar(throwable.message ?: "Unable to save recurring transaction"))
                formState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun toggleEnabled(item: RecurringItemUiModel) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val recurring = RecurringTransaction(
                id = item.id,
                title = item.title,
                amount = Money(item.amountValue, "USD"),
                type = item.type,
                categoryId = item.categoryId,
                accountId = item.accountId,
                frequency = item.frequency,
                nextRunDate = item.frequency.nextRunDate(),
                note = null,
                isEnabled = !item.isEnabled,
                createdAt = now,
                updatedAt = now,
            )

            runCatching {
                updateRecurringTransactionUseCase(recurring)
            }.onSuccess {
                effectChannel.send(
                    RecurringEffect.ShowSnackbar(
                        if (recurring.isEnabled) "Recurring transaction enabled" else "Recurring transaction disabled",
                    ),
                )
            }.onFailure { throwable ->
                effectChannel.send(RecurringEffect.ShowSnackbar(throwable.message ?: "Unable to update recurring transaction"))
            }
        }
    }

    fun deleteRecurring(id: String) {
        viewModelScope.launch {
            runCatching {
                deleteRecurringTransactionUseCase(id)
            }.onSuccess {
                effectChannel.send(RecurringEffect.ShowSnackbar("Recurring transaction deleted"))
            }.onFailure { throwable ->
                effectChannel.send(RecurringEffect.ShowSnackbar(throwable.message ?: "Unable to delete recurring transaction"))
            }
        }
    }

    private fun refreshData() {
        viewModelScope.launch {
            runCatching {
                refreshCategoriesUseCase()
                refreshAccountsUseCase()
                refreshRecurringTransactionsUseCase()
            }.onFailure { throwable ->
                errorMessage.update { throwable.message ?: "Unable to refresh recurring transactions." }
            }
        }
    }

    /**
     * The FIRST run of a new rule: one period from today (the app's original
     * behaviour, sent to the API as startDate). On edits the API ignores it:
     * the server keeps the schedule (Phase 8B).
     */
    private fun RecurrenceFrequency.nextRunDate(): Long {
        val calendar = Calendar.getInstance()
        when (this) {
            RecurrenceFrequency.WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, 7)
            RecurrenceFrequency.MONTHLY -> calendar.add(Calendar.MONTH, 1)
            RecurrenceFrequency.YEARLY -> calendar.add(Calendar.YEAR, 1)
        }
        return calendar.timeInMillis
    }
}
