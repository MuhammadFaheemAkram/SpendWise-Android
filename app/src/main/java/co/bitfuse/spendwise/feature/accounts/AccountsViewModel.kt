package co.bitfuse.spendwise.feature.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountType
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.usecase.account.AddAccountUseCase
import co.bitfuse.spendwise.domain.usecase.account.CalculateAccountBalanceUseCase
import co.bitfuse.spendwise.domain.usecase.account.DeleteAccountUseCase
import co.bitfuse.spendwise.domain.usecase.account.ObserveAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.account.RefreshAccountsUseCase
import co.bitfuse.spendwise.domain.usecase.account.UpdateAccountUseCase
import co.bitfuse.spendwise.domain.usecase.transaction.ObserveTransactionsUseCase
import co.bitfuse.spendwise.domain.usecase.transaction.RefreshTransactionsUseCase
import co.bitfuse.spendwise.feature.addtransaction.toPlainAmountText
import co.bitfuse.spendwise.feature.dashboard.format
import dagger.hilt.android.lifecycle.HiltViewModel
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
class AccountsViewModel @Inject constructor(
    observeAccountsUseCase: ObserveAccountsUseCase,
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val refreshAccountsUseCase: RefreshAccountsUseCase,
    private val refreshTransactionsUseCase: RefreshTransactionsUseCase,
    private val addAccountUseCase: AddAccountUseCase,
    private val updateAccountUseCase: UpdateAccountUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val calculateAccountBalanceUseCase: CalculateAccountBalanceUseCase,
) : ViewModel() {
    private val formState = MutableStateFlow(AccountFormUiState())
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<AccountsEffect>(Channel.BUFFERED)

    val uiState = combine(
        observeAccountsUseCase(),
        observeTransactionsUseCase(),
        formState,
        errorMessage,
    ) { accounts, transactions, form, error ->
        val balances = calculateAccountBalanceUseCase(accounts, transactions)
        AccountsUiState(
            isLoading = false,
            accounts = balances.map {
                AccountUiModel(
                    id = it.account.id,
                    name = it.account.name,
                    type = it.account.type,
                    startingBalance = it.account.balance.amount.toPlainAmountText(),
                    calculatedBalance = it.calculatedBalance.format(),
                    income = it.income.format(),
                    expenses = it.expenses.format(),
                )
            },
            totalBalance = Money(
                amount = balances.sumOf { it.calculatedBalance.amount },
                currency = balances.firstOrNull()?.calculatedBalance?.currency ?: "USD",
            ).format(),
            formState = form,
            errorMessage = error,
        )
    }
        .catch { throwable ->
            emit(AccountsUiState(isLoading = false, errorMessage = throwable.message ?: "Unable to load accounts."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AccountsUiState(),
        )

    val effects = effectChannel.receiveAsFlow()

    init {
        refreshData()
    }

    fun startCreateAccount() {
        formState.update { AccountFormUiState(isVisible = true) }
    }

    fun startEditAccount(account: AccountUiModel) {
        formState.update {
            AccountFormUiState(
                isVisible = true,
                accountId = account.id,
                name = account.name,
                type = account.type,
                startingBalance = account.startingBalance,
            )
        }
    }

    fun dismissForm() {
        formState.update { AccountFormUiState() }
    }

    fun updateName(name: String) {
        formState.update { it.copy(name = name, nameError = null) }
    }

    fun selectType(type: AccountType) {
        formState.update { it.copy(type = type) }
    }

    fun updateStartingBalance(balance: String) {
        formState.update { it.copy(startingBalance = balance, balanceError = null) }
    }

    fun saveAccount() {
        viewModelScope.launch {
            val form = formState.value
            val balance = form.startingBalance.toAmountOrNull()
            val nameError = if (form.name.isBlank()) "Enter an account name" else null
            val balanceError = when {
                form.startingBalance.isBlank() -> "Enter a starting balance"
                balance == null -> "Enter a valid balance"
                balance.signum() < 0 -> "Balance cannot be negative"
                else -> null
            }
            if (nameError != null || balanceError != null) {
                formState.update { it.copy(nameError = nameError, balanceError = balanceError) }
                return@launch
            }

            formState.update { it.copy(isSaving = true) }
            val account = Account(
                id = form.accountId ?: UUID.randomUUID().toString(),
                name = form.name.trim(),
                type = form.type,
                balance = Money(amount = requireNotNull(balance), currency = "USD"),
            )
            runCatching {
                if (form.isEditing) updateAccountUseCase(account) else addAccountUseCase(account)
            }.onSuccess {
                effectChannel.send(AccountsEffect.ShowSnackbar(if (form.isEditing) "Account updated" else "Account created"))
                formState.update { AccountFormUiState() }
            }.onFailure { throwable ->
                effectChannel.send(AccountsEffect.ShowSnackbar(throwable.message ?: "Unable to save account"))
                formState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteAccount(id: String) {
        viewModelScope.launch {
            runCatching { deleteAccountUseCase(id) }
                .onSuccess { effectChannel.send(AccountsEffect.ShowSnackbar("Account deleted")) }
                .onFailure { throwable ->
                    effectChannel.send(AccountsEffect.ShowSnackbar(throwable.message ?: "Unable to delete account"))
                }
        }
    }

    private fun refreshData() {
        viewModelScope.launch {
            runCatching {
                refreshAccountsUseCase()
                refreshTransactionsUseCase()
            }.onFailure { throwable ->
                errorMessage.update { throwable.message ?: "Unable to refresh accounts." }
            }
        }
    }
}
