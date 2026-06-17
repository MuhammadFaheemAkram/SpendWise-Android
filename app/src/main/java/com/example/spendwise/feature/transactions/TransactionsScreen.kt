package com.example.spendwise.feature.transactions

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.CategoryChip
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.FilterBottomSheet
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.SpendWiseTextField
import com.example.spendwise.core.designsystem.component.TransactionCard
import com.example.spendwise.domain.model.TransactionSortOption
import com.example.spendwise.domain.model.TransactionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onOpenTransaction: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = viewModel::refreshTransactions,
        modifier = modifier.fillMaxSize(),
    ) {
        TransactionsContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onOpenFilters = { showFilters = true },
            onOpenTransaction = onOpenTransaction,
            onRetry = viewModel::refreshTransactions,
        )
    }

    if (showFilters) {
        TransactionsFilterSheet(
            uiState = uiState,
            onDismissRequest = { showFilters = false },
            onTypeSelected = viewModel::selectType,
            onCategorySelected = viewModel::selectCategory,
            onAccountSelected = viewModel::selectAccount,
            onDateRangeSelected = viewModel::selectDateRange,
            onSortSelected = viewModel::selectSortOption,
            onClearFilters = viewModel::clearFilters,
        )
    }
}

@Composable
fun TransactionsContent(
    uiState: TransactionsUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenTransaction: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null -> ErrorState(
            title = "Transactions unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
            onRetry = onRetry,
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TransactionsToolbar(
                    uiState = uiState,
                    onSearchQueryChange = onSearchQueryChange,
                    onOpenFilters = onOpenFilters,
                )
            }
            if (uiState.transactions.isEmpty()) {
                item {
                    EmptyState(
                        title = "No transactions found",
                        message = "Try changing the search or filters.",
                        modifier = Modifier.fillParentMaxSize(),
                        contentPadding = PaddingValues(24.dp),
                    )
                }
            } else {
                items(
                    items = uiState.transactions,
                    key = { it.id },
                ) { transaction ->
                    TransactionCard(
                        title = transaction.title,
                        subtitle = transaction.subtitle,
                        amount = transaction.amount,
                        isIncome = transaction.isIncome,
                        onClick = { onOpenTransaction(transaction.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionsToolbar(
    uiState: TransactionsUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SpendWiseTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            label = "Search",
            placeholder = "Search title or notes",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                )
            },
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CategoryChip(
                label = "All",
                selected = uiState.selectedType == null,
                onClick = {},
            )
            CategoryChip(
                label = uiState.selectedType?.name?.lowercase()?.replaceFirstChar { it.titlecase() } ?: "Type",
                selected = uiState.selectedType != null,
                onClick = onOpenFilters,
            )
            OutlinedButton(onClick = onOpenFilters) {
                Icon(
                    imageVector = Icons.Outlined.FilterList,
                    contentDescription = null,
                )
                Text(
                    text = "Filters",
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            OutlinedButton(onClick = onOpenFilters) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Sort,
                    contentDescription = null,
                )
                Text(
                    text = uiState.sortOption.label,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionsFilterSheet(
    uiState: TransactionsUiState,
    onDismissRequest: () -> Unit,
    onTypeSelected: (TransactionType?) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onAccountSelected: (String?) -> Unit,
    onDateRangeSelected: (DateRangeFilter) -> Unit,
    onSortSelected: (TransactionSortOption) -> Unit,
    onClearFilters: () -> Unit,
) {
    FilterBottomSheet(
        title = "Filter transactions",
        onDismissRequest = onDismissRequest,
    ) {
        FilterSection(title = "Type") {
            FilterChipRow {
                CategoryChip(
                    label = "All",
                    selected = uiState.selectedType == null,
                    onClick = { onTypeSelected(null) },
                )
                TransactionType.entries.forEach { type ->
                    CategoryChip(
                        label = type.label,
                        selected = uiState.selectedType == type,
                        onClick = { onTypeSelected(type) },
                    )
                }
            }
        }
        FilterSection(title = "Date range") {
            FilterChipRow {
                DateRangeFilter.entries.forEach { dateRange ->
                    CategoryChip(
                        label = dateRange.label,
                        selected = uiState.selectedDateRange == dateRange,
                        onClick = { onDateRangeSelected(dateRange) },
                    )
                }
            }
        }
        FilterSection(title = "Category") {
            FilterChipRow {
                CategoryChip(
                    label = "All",
                    selected = uiState.selectedCategoryId == null,
                    onClick = { onCategorySelected(null) },
                )
                uiState.categories.forEach { category ->
                    CategoryChip(
                        label = category.label,
                        selected = uiState.selectedCategoryId == category.id,
                        onClick = { onCategorySelected(category.id) },
                    )
                }
            }
        }
        FilterSection(title = "Account") {
            FilterChipRow {
                CategoryChip(
                    label = "All",
                    selected = uiState.selectedAccountId == null,
                    onClick = { onAccountSelected(null) },
                )
                uiState.accounts.forEach { account ->
                    CategoryChip(
                        label = account.label,
                        selected = uiState.selectedAccountId == account.id,
                        onClick = { onAccountSelected(account.id) },
                    )
                }
            }
        }
        FilterSection(title = "Sort") {
            FilterChipRow {
                TransactionSortOption.entries.forEach { option ->
                    CategoryChip(
                        label = option.label,
                        selected = uiState.sortOption == option,
                        onClick = { onSortSelected(option) },
                    )
                }
            }
        }
        OutlinedButton(
            onClick = onClearFilters,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Clear filters")
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChipRow(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

private val TransactionType.label: String
    get() = name.lowercase().replaceFirstChar { it.titlecase() }

private val TransactionSortOption.label: String
    get() = when (this) {
        TransactionSortOption.NEWEST -> "Newest"
        TransactionSortOption.OLDEST -> "Oldest"
        TransactionSortOption.HIGHEST_AMOUNT -> "Highest"
        TransactionSortOption.LOWEST_AMOUNT -> "Lowest"
    }
