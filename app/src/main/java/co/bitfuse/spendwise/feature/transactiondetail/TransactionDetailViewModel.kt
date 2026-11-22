package co.bitfuse.spendwise.feature.transactiondetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.core.navigation.SpendWiseRoute
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.usecase.account.ObserveAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.account.RefreshAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.category.RefreshCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.transaction.DeleteTransactionUseCase
import co.bitfuse.spendwise.domain.usecase.transaction.GetTransactionDetailUseCase
import co.bitfuse.spendwise.domain.usecase.transaction.UpdateTransactionUseCase
import co.bitfuse.spendwise.feature.addtransaction.AddTransactionUiState
import co.bitfuse.spendwise.feature.addtransaction.TransactionFormValidator
import co.bitfuse.spendwise.feature.addtransaction.toFormOption
import co.bitfuse.spendwise.feature.addtransaction.toPlainAmountText
import co.bitfuse.spendwise.feature.dashboard.format
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import co.bitfuse.spendwise.domain.model.toAmountOrNull

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    observeAccountsUseCase: ObserveAccountsUseCase,
    private val refreshCategoriesUseCase: RefreshCategoriesUseCase,
    private val refreshAccountsUseCase: RefreshAccountsUseCase,
    private val getTransactionDetailUseCase: GetTransactionDetailUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val validator: TransactionFormValidator,
) : ViewModel() {
    private val transactionId = checkNotNull(
        savedStateHandle.get<String>(SpendWiseRoute.TransactionDetail.ARG_TRANSACTION_ID),
    )
    private val loadedTransaction = MutableStateFlow<Transaction?>(null)
    private val formState = MutableStateFlow(AddTransactionUiState())
    private val isLoading = MutableStateFlow(true)
    private val isEditMode = MutableStateFlow(false)
    private val showDeleteDialog = MutableStateFlow(false)
    private val isDeleting = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<TransactionDetailEffect>(Channel.BUFFERED)

    val uiState = combine(
        loadedTransaction,
        formState,
        observeCategoriesUseCase(),
        observeAccountsUseCase(),
        isLoading,
        isEditMode,
        showDeleteDialog,
        isDeleting,
        errorMessage,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val transaction = values[0] as Transaction?
        val form = values[1] as AddTransactionUiState
        @Suppress("UNCHECKED_CAST")
        val categories = values[2] as List<co.bitfuse.spendwise.domain.model.Category>
        @Suppress("UNCHECKED_CAST")
        val accounts = values[3] as List<co.bitfuse.spendwise.domain.model.Account>
        val categoryOptions = categories.map { it.toFormOption() }
        val accountOptions = accounts.map { it.toFormOption() }
        val categoryById = categories.associateBy { it.id }
        val accountById = accounts.associateBy { it.id }

        TransactionDetailUiState(
            isLoading = values[4] as Boolean,
            transaction = transaction?.toDetailUiModel(
                categoryName = categoryById[transaction.categoryId]?.name ?: "Uncategorized",
                accountName = accountById[transaction.accountId]?.name ?: "Unknown account",
            ),
            formState = form.copy(
                categories = categoryOptions,
                accounts = accountOptions,
            ),
            isEditMode = values[5] as Boolean,
            showDeleteDialog = values[6] as Boolean,
            isDeleting = values[7] as Boolean,
            errorMessage = values[8] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionDetailUiState(),
    )

    val effects = effectChannel.receiveAsFlow()

    init {
        refreshFormData()
        loadTransaction()
    }

    fun enterEditMode() {
        isEditMode.update { true }
    }

    fun cancelEditMode() {
        loadedTransaction.value?.let { populateForm(it) }
        isEditMode.update { false }
    }

    fun updateTitle(title: String) {
        formState.update { it.copy(title = title, titleError = null) }
    }

    fun updateAmount(amount: String) {
        formState.update { it.copy(amount = amount, amountError = null) }
    }

    fun selectType(type: TransactionType) {
        formState.update {
            it.copy(
                selectedType = type,
                selectedCategoryId = null,
                categoryError = null,
            )
        }
    }

    fun selectCategory(categoryId: String) {
        formState.update { it.copy(selectedCategoryId = categoryId, categoryError = null) }
    }

    fun selectAccount(accountId: String) {
        formState.update { it.copy(selectedAccountId = accountId, accountError = null) }
    }

    fun selectDate(date: Long) {
        formState.update { it.copy(selectedDate = date) }
    }

    fun updateNote(note: String) {
        formState.update { it.copy(note = note) }
    }

    fun updateTransaction() {
        viewModelScope.launch {
            val current = loadedTransaction.value ?: return@launch
            val state = uiState.value.formState
            val validation = validator.validate(state)
            if (!validation.isValid) {
                formState.update {
                    it.copy(
                        titleError = validation.titleError,
                        amountError = validation.amountError,
                        categoryError = validation.categoryError,
                        accountError = validation.accountError,
                    )
                }
                return@launch
            }

            formState.update { it.copy(isSaving = true) }
            val updated = current.copy(
                title = state.title.trim(),
                amount = Money(amount = requireNotNull(state.amount.toAmountOrNull()), currency = current.amount.currency),
                type = state.selectedType,
                categoryId = requireNotNull(state.selectedCategoryId),
                accountId = requireNotNull(state.selectedAccountId),
                date = state.selectedDate,
                note = state.note.trim().ifBlank { null },
                updatedAt = System.currentTimeMillis(),
            )

            runCatching { updateTransactionUseCase(updated) }
                .onSuccess {
                    loadedTransaction.update { updated }
                    isEditMode.update { false }
                    effectChannel.send(TransactionDetailEffect.ShowSnackbar("Transaction updated"))
                }
                .onFailure { throwable ->
                    effectChannel.send(
                        TransactionDetailEffect.ShowSnackbar(
                            throwable.message ?: "Unable to update transaction",
                        ),
                    )
                }
            formState.update { it.copy(isSaving = false) }
        }
    }

    fun requestDelete() {
        showDeleteDialog.update { true }
    }

    fun dismissDeleteDialog() {
        showDeleteDialog.update { false }
    }

    fun confirmDelete() {
        viewModelScope.launch {
            isDeleting.update { true }
            showDeleteDialog.update { false }
            runCatching { deleteTransactionUseCase(transactionId) }
                .onSuccess {
                    effectChannel.send(TransactionDetailEffect.ShowSnackbar("Transaction deleted"))
                    effectChannel.send(TransactionDetailEffect.NavigateBack)
                }
                .onFailure { throwable ->
                    effectChannel.send(
                        TransactionDetailEffect.ShowSnackbar(
                            throwable.message ?: "Unable to delete transaction",
                        ),
                    )
                }
            isDeleting.update { false }
        }
    }

    private fun loadTransaction() {
        viewModelScope.launch {
            isLoading.update { true }
            errorMessage.update { null }
            val transaction = getTransactionDetailUseCase(transactionId)
            if (transaction == null) {
                errorMessage.update { "Transaction not found" }
            } else {
                loadedTransaction.update { transaction }
                populateForm(transaction)
            }
            isLoading.update { false }
        }
    }

    private fun refreshFormData() {
        viewModelScope.launch {
            runCatching {
                refreshCategoriesUseCase()
                refreshAccountsUseCase()
            }
        }
    }

    private fun populateForm(transaction: Transaction) {
        formState.update {
            it.copy(
                title = transaction.title,
                amount = transaction.amount.amount.toPlainAmountText(),
                selectedType = transaction.type,
                selectedCategoryId = transaction.categoryId,
                selectedAccountId = transaction.accountId,
                selectedDate = transaction.date,
                note = transaction.note.orEmpty(),
                titleError = null,
                amountError = null,
                categoryError = null,
                accountError = null,
                isSaving = false,
            )
        }
    }
}

private fun Transaction.toDetailUiModel(
    categoryName: String,
    accountName: String,
): TransactionDetailUiModel = TransactionDetailUiModel(
    id = id,
    title = title,
    amount = amount.format(),
    type = type.name.lowercase().replaceFirstChar { it.titlecase() },
    categoryName = categoryName,
    accountName = accountName,
    date = date.toDetailDateLabel(),
    note = note ?: "No notes",
    createdAt = createdAt.toDetailDateLabel(),
    updatedAt = updatedAt.toDetailDateLabel(),
)

private fun Long.toDetailDateLabel(): String =
    SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(this))
