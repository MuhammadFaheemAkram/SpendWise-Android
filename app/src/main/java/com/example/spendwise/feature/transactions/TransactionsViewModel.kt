package com.example.spendwise.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.domain.model.TransactionSortOption
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.domain.usecase.account.ObserveAccountsUseCase
import com.example.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import com.example.spendwise.domain.usecase.transaction.FilterTransactionsUseCase
import com.example.spendwise.domain.usecase.transaction.ObserveTransactionsUseCase
import com.example.spendwise.domain.usecase.transaction.RefreshTransactionsUseCase
import com.example.spendwise.domain.usecase.transaction.SearchTransactionsUseCase
import com.example.spendwise.domain.usecase.transaction.SortTransactionsUseCase
import com.example.spendwise.feature.dashboard.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    observeAccountsUseCase: ObserveAccountsUseCase,
    private val refreshTransactionsUseCase: RefreshTransactionsUseCase,
    private val searchTransactionsUseCase: SearchTransactionsUseCase,
    private val filterTransactionsUseCase: FilterTransactionsUseCase,
    private val sortTransactionsUseCase: SortTransactionsUseCase,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val selectedType = MutableStateFlow<TransactionType?>(null)
    private val selectedCategoryId = MutableStateFlow<String?>(null)
    private val selectedAccountId = MutableStateFlow<String?>(null)
    private val selectedDateRange = MutableStateFlow(DateRangeFilter.ALL_TIME)
    private val sortOption = MutableStateFlow(TransactionSortOption.NEWEST)
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState = combine(
        observeTransactionsUseCase(),
        observeCategoriesUseCase(),
        observeAccountsUseCase(),
        searchQuery,
        selectedType,
        selectedCategoryId,
        selectedAccountId,
        selectedDateRange,
        sortOption,
        isRefreshing,
        errorMessage,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val transactions = values[0] as List<com.example.spendwise.domain.model.Transaction>
        @Suppress("UNCHECKED_CAST")
        val categories = values[1] as List<com.example.spendwise.domain.model.Category>
        @Suppress("UNCHECKED_CAST")
        val accounts = values[2] as List<com.example.spendwise.domain.model.Account>
        val query = values[3] as String
        val type = values[4] as TransactionType?
        val categoryId = values[5] as String?
        val accountId = values[6] as String?
        val dateRange = values[7] as DateRangeFilter
        val sort = values[8] as TransactionSortOption
        val refreshing = values[9] as Boolean
        val error = values[10] as String?
        val (startDate, endDate) = dateRange.toEpochRange()
        val categoryById = categories.associateBy { it.id }
        val accountById = accounts.associateBy { it.id }

        val visibleTransactions = transactions
            .let { searchTransactionsUseCase(it, query) }
            .let {
                filterTransactionsUseCase(
                    transactions = it,
                    type = type,
                    categoryId = categoryId,
                    accountId = accountId,
                    startDate = startDate,
                    endDate = endDate,
                )
            }
            .let { sortTransactionsUseCase(it, sort) }
            .map { it.toUiModel(categoriesById = categoryById, accountsById = accountById) }

        TransactionsUiState(
            isLoading = false,
            isRefreshing = refreshing,
            transactions = visibleTransactions,
            categories = categories.map { FilterOptionUiModel(id = it.id, label = it.name) },
            accounts = accounts.map { FilterOptionUiModel(id = it.id, label = it.name) },
            searchQuery = query,
            selectedType = type,
            selectedCategoryId = categoryId,
            selectedAccountId = accountId,
            selectedDateRange = dateRange,
            sortOption = sort,
            errorMessage = error,
        )
    }
        .onStart { emit(TransactionsUiState()) }
        .catch { throwable ->
            emit(
                TransactionsUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to load transactions.",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionsUiState(),
        )

    init {
        refreshTransactions()
    }

    fun refreshTransactions() {
        viewModelScope.launch {
            isRefreshing.update { true }
            errorMessage.update { null }
            runCatching { refreshTransactionsUseCase() }
                .onFailure { throwable ->
                    errorMessage.update { throwable.message ?: "Unable to refresh transactions." }
                }
            isRefreshing.update { false }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.update { query }
    }

    fun selectType(type: TransactionType?) {
        selectedType.update { type }
    }

    fun selectCategory(categoryId: String?) {
        selectedCategoryId.update { categoryId }
    }

    fun selectAccount(accountId: String?) {
        selectedAccountId.update { accountId }
    }

    fun selectDateRange(dateRange: DateRangeFilter) {
        selectedDateRange.update { dateRange }
    }

    fun selectSortOption(option: TransactionSortOption) {
        sortOption.update { option }
    }

    fun clearFilters() {
        selectedType.update { null }
        selectedCategoryId.update { null }
        selectedAccountId.update { null }
        selectedDateRange.update { DateRangeFilter.ALL_TIME }
    }
}

private fun DateRangeFilter.toEpochRange(): Pair<Long?, Long?> = when (this) {
    DateRangeFilter.ALL_TIME -> null to null
    DateRangeFilter.THIS_MONTH -> {
        val start = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
            add(Calendar.MILLISECOND, -1)
        }
        start.timeInMillis to end.timeInMillis
    }

    DateRangeFilter.LAST_30_DAYS -> {
        val end = Calendar.getInstance()
        val start = (end.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -30) }
        start.timeInMillis to end.timeInMillis
    }
}
