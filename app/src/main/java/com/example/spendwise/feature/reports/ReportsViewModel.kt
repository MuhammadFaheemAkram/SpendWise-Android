package com.example.spendwise.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.domain.usecase.category.RefreshCategoriesUseCase
import com.example.spendwise.domain.usecase.report.GenerateMonthlyReportUseCase
import com.example.spendwise.domain.usecase.transaction.RefreshTransactionsUseCase
import com.example.spendwise.feature.dashboard.format
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val generateMonthlyReportUseCase: GenerateMonthlyReportUseCase,
    private val refreshTransactionsUseCase: RefreshTransactionsUseCase,
    private val refreshCategoriesUseCase: RefreshCategoriesUseCase,
) : ViewModel() {
    private val selectedMonth = MutableStateFlow(currentMonthKey())
    private val effectChannel = Channel<ReportsEffect>(Channel.BUFFERED)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState = selectedMonth.flatMapLatest { month ->
        generateMonthlyReportUseCase(month).map { report ->
            val totalSpending = report.spendingByCategory.sumOf { it.amount.amount }
            ReportsUiState(
                isLoading = false,
                selectedMonth = month,
                totalIncome = report.totalIncome.format(),
                totalExpense = report.totalExpense.format(),
                netBalance = report.netBalance.format(),
                topCategory = report.topSpendingCategory?.categoryName ?: "No spending",
                highestTransaction = report.highestTransaction?.let {
                    "${it.title} • ${it.amount.format()}"
                } ?: "No transactions",
                spendingByCategory = report.spendingByCategory.map {
                    ReportCategorySpendingUiModel(
                        categoryName = it.categoryName,
                        amount = it.amount.format(),
                        amountValue = it.amount.amount,
                        colorHex = it.colorHex,
                        percentage = if (totalSpending > 0.0) (it.amount.amount / totalSpending).toFloat() else 0f,
                    )
                },
            )
        }
    }
        .catch { throwable ->
            emit(ReportsUiState(isLoading = false, selectedMonth = selectedMonth.value, errorMessage = throwable.message))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReportsUiState(selectedMonth = selectedMonth.value),
        )

    val effects = effectChannel.receiveAsFlow()

    init {
        refreshData()
    }

    fun selectPreviousMonth() {
        selectedMonth.update { it.shiftMonth(-1) }
    }

    fun selectNextMonth() {
        selectedMonth.update { it.shiftMonth(1) }
    }

    fun exportReport() {
        viewModelScope.launch {
            effectChannel.send(ReportsEffect.ShowSnackbar("Demo report exported for ${selectedMonth.value}"))
        }
    }

    private fun refreshData() {
        viewModelScope.launch {
            runCatching {
                refreshCategoriesUseCase()
                refreshTransactionsUseCase()
            }
        }
    }
}

private fun currentMonthKey(): String =
    SimpleDateFormat("yyyy-MM", Locale.US).format(Calendar.getInstance().time)

private fun String.shiftMonth(monthOffset: Int): String {
    val formatter = SimpleDateFormat("yyyy-MM", Locale.US)
    val calendar = Calendar.getInstance()
    calendar.time = requireNotNull(formatter.parse(this))
    calendar.add(Calendar.MONTH, monthOffset)
    return formatter.format(calendar.time)
}
