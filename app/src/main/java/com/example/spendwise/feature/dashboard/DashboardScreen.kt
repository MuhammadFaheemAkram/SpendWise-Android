package com.example.spendwise.feature.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.BalanceCard
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.MonthSelector
import com.example.spendwise.core.designsystem.component.SummaryCard
import com.example.spendwise.core.designsystem.component.TransactionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = viewModel::refreshDashboard,
        modifier = modifier.fillMaxSize(),
    ) {
        DashboardContent(
            uiState = uiState,
            onPreviousMonth = viewModel::selectPreviousMonth,
            onNextMonth = viewModel::selectNextMonth,
            onRetry = viewModel::refreshDashboard,
        )
    }
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null && uiState.summary == null -> ErrorState(
            title = "Dashboard unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
            onRetry = onRetry,
        )

        uiState.summary == null -> EmptyState(
            title = "No dashboard data",
            message = "Refresh to load demo finance data.",
            modifier = modifier,
        )

        else -> DashboardSuccessContent(
            uiState = uiState,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            modifier = modifier,
        )
    }
}

@Composable
private fun DashboardSuccessContent(
    uiState: DashboardUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = requireNotNull(uiState.summary)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            MonthSelector(
                monthLabel = uiState.selectedMonth.toReadableMonth(),
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
            )
        }
        item {
            BalanceCard(
                balance = summary.balance,
                income = summary.totalIncome,
                expenses = summary.totalExpense,
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SummaryCard(
                    title = "Budget left",
                    value = summary.remainingBudget,
                    subtitle = "Available this month",
                    icon = Icons.Outlined.Savings,
                    modifier = Modifier.weight(1f),
                )
                SummaryCard(
                    title = "Top category",
                    value = summary.topCategoryName,
                    subtitle = "Highest spending",
                    icon = Icons.Outlined.PieChart,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            SpendingByCategoryCard(spendingByCategory = uiState.spendingByCategory)
        }
        item {
            SummaryCard(
                title = "Total expense",
                value = summary.totalExpense,
                subtitle = "Across tracked accounts",
                icon = Icons.Outlined.AccountBalanceWallet,
            )
        }
        item {
            Text(
                text = "Recent transactions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (summary.recentTransactions.isEmpty()) {
            item {
                EmptyTransactionsCard()
            }
        } else {
            items(
                items = summary.recentTransactions,
                key = { it.id },
            ) { transaction ->
                TransactionCard(
                    title = transaction.title,
                    subtitle = transaction.subtitle,
                    amount = transaction.amount,
                    isIncome = transaction.isIncome,
                )
            }
        }
    }
}

@Composable
private fun SpendingByCategoryCard(
    spendingByCategory: List<CategorySpendingUiModel>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Spending by category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (spendingByCategory.isEmpty()) {
                Text(
                    text = "No expense transactions for this month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                SpendingBarChart(spendingByCategory = spendingByCategory.take(5))
                spendingByCategory.take(5).forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = item.categoryName, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = item.amount,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingBarChart(
    spendingByCategory: List<CategorySpendingUiModel>,
    modifier: Modifier = Modifier,
) {
    val fallbackColor = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp),
    ) {
        val gap = 10.dp.toPx()
        val barWidth = (size.width - gap * (spendingByCategory.size - 1)) / spendingByCategory.size
        spendingByCategory.forEachIndexed { index, item ->
            val height = size.height * item.percentage.coerceIn(0.05f, 1f)
            val color = item.colorHex.toComposeColor(fallbackColor)
            drawRoundRect(
                color = color,
                topLeft = Offset(
                    x = index * (barWidth + gap),
                    y = size.height - height,
                ),
                size = Size(width = barWidth, height = height),
            )
        }
    }
}

@Composable
private fun EmptyTransactionsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Text(
            text = "No recent transactions for this month.",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun String.toComposeColor(fallback: Color): Color =
    runCatching { Color(ColorUtils.setAlphaComponent(android.graphics.Color.parseColor(this), 255)) }
        .getOrDefault(fallback)
