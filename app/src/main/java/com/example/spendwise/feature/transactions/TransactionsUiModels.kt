package com.example.spendwise.feature.transactions

import com.example.spendwise.domain.model.TransactionSortOption
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.feature.dashboard.TransactionUiModel

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val transactions: List<TransactionUiModel> = emptyList(),
    val categories: List<FilterOptionUiModel> = emptyList(),
    val accounts: List<FilterOptionUiModel> = emptyList(),
    val searchQuery: String = "",
    val selectedType: TransactionType? = null,
    val selectedCategoryId: String? = null,
    val selectedAccountId: String? = null,
    val selectedDateRange: DateRangeFilter = DateRangeFilter.ALL_TIME,
    val sortOption: TransactionSortOption = TransactionSortOption.NEWEST,
    val errorMessage: String? = null,
)

data class FilterOptionUiModel(
    val id: String,
    val label: String,
)

enum class DateRangeFilter(val label: String) {
    ALL_TIME("All time"),
    THIS_MONTH("This month"),
    LAST_30_DAYS("Last 30 days"),
}
