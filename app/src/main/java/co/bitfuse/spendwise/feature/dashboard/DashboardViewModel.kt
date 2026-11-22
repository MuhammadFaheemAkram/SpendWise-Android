package co.bitfuse.spendwise.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.dashboard.ObserveDashboardSummaryUseCase
import co.bitfuse.spendwise.domain.usecase.dashboard.ObserveSpendingByCategoryUseCase
import co.bitfuse.spendwise.domain.usecase.dashboard.RefreshDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import co.bitfuse.spendwise.domain.usecase.sync.ObserveDataChangesUseCase
import kotlinx.coroutines.flow.collectLatest

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val observeDashboardSummaryUseCase: ObserveDashboardSummaryUseCase,
    private val observeSpendingByCategoryUseCase: ObserveSpendingByCategoryUseCase,
    private val observeCategoriesUseCase: ObserveCategoriesUseCase,
    private val refreshDashboardUseCase: RefreshDashboardUseCase,
    private val observeDataChangesUseCase: ObserveDataChangesUseCase,
) : ViewModel() {
    private val selectedMonth = MutableStateFlow(currentMonthKey())
    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val contentState = selectedMonth.flatMapLatest { month ->
        combine(
            observeDashboardSummaryUseCase(month),
            observeSpendingByCategoryUseCase(month),
            observeCategoriesUseCase(),
        ) { summary, spendingByCategory, categories ->
            val totalSpending = spendingByCategory.sumOf { it.amount.amount }
            DashboardUiState(
                isLoading = false,
                selectedMonth = month,
                summary = summary.toUiModel(categories),
                spendingByCategory = spendingByCategory.map { it.toUiModel(totalSpending) },
            )
        }
    }
        .onStart { emit(DashboardUiState(selectedMonth = selectedMonth.value)) }
        .catch { throwable ->
            emit(
                DashboardUiState(
                    isLoading = false,
                    selectedMonth = selectedMonth.value,
                    errorMessage = throwable.message ?: "Unable to load dashboard.",
                ),
            )
        }

    val uiState = combine(
        contentState,
        selectedMonth,
        isRefreshing,
        errorMessage,
    ) { state, month, refreshing, error ->
        state.copy(
            selectedMonth = month,
            isRefreshing = refreshing,
            errorMessage = error ?: state.errorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(selectedMonth = selectedMonth.value),
    )

    init {
        // Phase 8B: the SERVER calculates the dashboard, so ask it again when
        // the month changes or when the user's data changed (a transaction
        // was added on another screen). collectLatest cancels a refresh that
        // is still running if the user taps to the next month.
        viewModelScope.launch {
            combine(selectedMonth, observeDataChangesUseCase()) { month, _ -> month }
                .collectLatest { month -> refresh(month) }
        }
    }

    /** Pull-to-refresh / retry button. */
    fun refreshDashboard() {
        viewModelScope.launch { refresh(selectedMonth.value) }
    }

    private suspend fun refresh(month: String) {
        isRefreshing.update { true }
        errorMessage.update { null }
        runCatching { refreshDashboardUseCase(month) }
            .onFailure { throwable ->
                // Offline: the last saved dashboard for this month is still shown.
                errorMessage.update { throwable.message ?: "Unable to refresh dashboard." }
            }
        isRefreshing.update { false }
    }

    fun selectPreviousMonth() {
        selectedMonth.update { it.shiftMonth(monthOffset = -1) }
    }

    fun selectNextMonth() {
        selectedMonth.update { it.shiftMonth(monthOffset = 1) }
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
