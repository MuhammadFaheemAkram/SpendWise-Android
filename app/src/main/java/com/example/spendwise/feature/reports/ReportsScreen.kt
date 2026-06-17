package com.example.spendwise.feature.reports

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
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.MonthSelector
import com.example.spendwise.core.designsystem.component.SpendWiseButton
import com.example.spendwise.core.designsystem.component.SummaryCard
import com.example.spendwise.feature.dashboard.toReadableMonth

@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ReportsEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        ReportsContent(
            uiState = uiState,
            onPreviousMonth = viewModel::selectPreviousMonth,
            onNextMonth = viewModel::selectNextMonth,
            onExportReport = viewModel::exportReport,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun ReportsContent(
    uiState: ReportsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onExportReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null -> ErrorState(
            title = "Reports unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
        )

        else -> LazyColumn(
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
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Income", uiState.totalIncome, Modifier.weight(1f), icon = Icons.Outlined.BarChart)
                    SummaryCard("Expense", uiState.totalExpense, Modifier.weight(1f), icon = Icons.Outlined.PieChart)
                }
            }
            item {
                SummaryCard(
                    title = "Net balance",
                    value = uiState.netBalance,
                    subtitle = "Income minus expenses",
                    icon = Icons.Outlined.BarChart,
                )
            }
            item {
                ReportChartCard(uiState.spendingByCategory)
            }
            item {
                SummaryCard(
                    title = "Top category",
                    value = uiState.topCategory,
                    subtitle = "Highest category spending",
                    icon = Icons.Outlined.PieChart,
                )
            }
            item {
                SummaryCard(
                    title = "Highest transaction",
                    value = uiState.highestTransaction,
                    subtitle = "Largest transaction in this month",
                    icon = Icons.Outlined.BarChart,
                )
            }
            item {
                SpendWiseButton(
                    text = "Export demo report",
                    onClick = onExportReport,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        androidx.compose.material3.Icon(Icons.Outlined.FileDownload, contentDescription = null)
                    },
                )
            }
        }
    }
}

@Composable
private fun ReportChartCard(spending: List<ReportCategorySpendingUiModel>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Spending by category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (spending.isEmpty()) {
                EmptyState(
                    title = "No spending",
                    message = "Expense transactions will appear here.",
                    modifier = Modifier.height(160.dp),
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                ) {
                    val gap = 10.dp.toPx()
                    val barWidth = (size.width - gap * (spending.size - 1)) / spending.size
                    spending.forEachIndexed { index, item ->
                        val barHeight = size.height * item.percentage.coerceIn(0.05f, 1f)
                        drawRoundRect(
                            color = item.colorHex.toColor(),
                            topLeft = Offset(index * (barWidth + gap), size.height - barHeight),
                            size = Size(barWidth, barHeight),
                        )
                    }
                }
                spending.forEach {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(it.categoryName, style = MaterialTheme.typography.bodyMedium)
                        Text(it.amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun String.toColor(): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrDefault(Color.Gray)
