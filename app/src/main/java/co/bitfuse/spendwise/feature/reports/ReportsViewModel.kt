package co.bitfuse.spendwise.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.usecase.report.GenerateMonthlyReportUseCase
import co.bitfuse.spendwise.feature.dashboard.format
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
import co.bitfuse.spendwise.domain.model.shareOf
import co.bitfuse.spendwise.domain.usecase.report.RefreshMonthlyReportUseCase
import co.bitfuse.spendwise.domain.usecase.sync.ObserveDataChangesUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val generateMonthlyReportUseCase: GenerateMonthlyReportUseCase,
    private val refreshMonthlyReportUseCase: RefreshMonthlyReportUseCase,
    private val observeDataChangesUseCase: ObserveDataChangesUseCase,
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
                        amountValue = it.amount.amount.toDouble(), // only used to size the chart
                        colorHex = it.colorHex,
                        percentage = it.amount.amount.shareOf(totalSpending),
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
        // Phase 8B: refresh when the month or the user's data changes (see DashboardViewModel).
        viewModelScope.launch {
            combine(selectedMonth, observeDataChangesUseCase()) { month, _ -> month }
                .collectLatest { month -> runCatching { refreshMonthlyReportUseCase(month) } }
        }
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
