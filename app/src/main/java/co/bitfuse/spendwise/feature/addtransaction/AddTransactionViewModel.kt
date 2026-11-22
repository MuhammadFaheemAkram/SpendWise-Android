package co.bitfuse.spendwise.feature.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.usecase.account.ObserveAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.account.RefreshAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.category.RefreshCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.transaction.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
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
class AddTransactionViewModel @Inject constructor(
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    observeAccountsUseCase: ObserveAccountsUseCase,
    private val refreshCategoriesUseCase: RefreshCategoriesUseCase,
    private val refreshAccountsUseCase: RefreshAccountsUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val validator: TransactionFormValidator,
) : ViewModel() {
    private val formState = MutableStateFlow(AddTransactionUiState())
    private val effectChannel = Channel<AddTransactionEffect>(Channel.BUFFERED)

    val uiState = combine(
        formState,
        observeCategoriesUseCase(),
        observeAccountsUseCase(),
    ) { state, categories, accounts ->
        val categoryOptions = categories.map { it.toFormOption() }
        val selectedCategoryId = state.selectedCategoryId
            ?.takeIf { id -> categoryOptions.any { it.id == id && it.type == state.selectedType } }

        state.copy(
            categories = categoryOptions,
            accounts = accounts.map { it.toFormOption() },
            selectedCategoryId = selectedCategoryId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AddTransactionUiState(),
    )

    val effects = effectChannel.receiveAsFlow()

    init {
        refreshFormData()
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

    fun saveTransaction() {
        viewModelScope.launch {
            val state = uiState.value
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
            val now = System.currentTimeMillis()
            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                title = state.title.trim(),
                // Phase 8A: the currency is the ACCOUNT's (the server ignores this value).
                amount = Money(amount = requireNotNull(state.amount.toAmountOrNull()), currency = "USD"),
                type = state.selectedType,
                categoryId = requireNotNull(state.selectedCategoryId),
                accountId = requireNotNull(state.selectedAccountId),
                date = state.selectedDate,
                note = state.note.trim().ifBlank { null },
                createdAt = now,
                updatedAt = now,
            )

            runCatching { addTransactionUseCase(transaction) }
                .onSuccess {
                    effectChannel.send(AddTransactionEffect.ShowSnackbar("Transaction saved"))
                    effectChannel.send(AddTransactionEffect.NavigateBack)
                }
                .onFailure { throwable ->
                    effectChannel.send(
                        AddTransactionEffect.ShowSnackbar(
                            throwable.message ?: "Unable to save transaction",
                        ),
                    )
                }
            formState.update { it.copy(isSaving = false) }
        }
    }

    private fun refreshFormData() {
        viewModelScope.launch {
            runCatching {
                refreshCategoriesUseCase()
                refreshAccountsUseCase()
            }.onFailure { throwable ->
                effectChannel.send(
                    AddTransactionEffect.ShowSnackbar(
                        throwable.message ?: "Unable to load categories and accounts",
                    ),
                )
            }
        }
    }
}
