package co.bitfuse.spendwise.feature.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.usecase.budget.AddBudgetUseCase
import co.bitfuse.spendwise.domain.usecase.budget.CalculateBudgetProgressUseCase
import co.bitfuse.spendwise.domain.usecase.budget.DeleteBudgetUseCase
import co.bitfuse.spendwise.domain.usecase.budget.ObserveBudgetsUseCase
import co.bitfuse.spendwise.domain.usecase.budget.RefreshBudgetsUseCase
import co.bitfuse.spendwise.domain.usecase.budget.UpdateBudgetUseCase
import co.bitfuse.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import co.bitfuse.spendwise.domain.usecase.category.RefreshCategoriesUseCase
import co.bitfuse.spendwise.feature.dashboard.format
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import co.bitfuse.spendwise.domain.model.toAmountOrNull
import co.bitfuse.spendwise.domain.usecase.sync.ObserveDataChangesUseCase
import kotlinx.coroutines.flow.collectLatest

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val observeBudgetsUseCase: ObserveBudgetsUseCase,
    private val observeCategoriesUseCase: ObserveCategoriesUseCase,
    private val refreshBudgetsUseCase: RefreshBudgetsUseCase,
    private val refreshCategoriesUseCase: RefreshCategoriesUseCase,
    private val addBudgetUseCase: AddBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase,
    private val deleteBudgetUseCase: DeleteBudgetUseCase,
    private val calculateBudgetProgressUseCase: CalculateBudgetProgressUseCase,
    private val observeDataChangesUseCase: ObserveDataChangesUseCase,
) : ViewModel() {
    private val selectedMonth = MutableStateFlow(currentMonthKey())
    private val formState = MutableStateFlow(BudgetFormUiState())
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<BudgetsEffect>(Channel.BUFFERED)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val budgetsForMonth = selectedMonth.flatMapLatest { observeBudgetsUseCase(it) }

    val uiState = combine(
        selectedMonth,
        budgetsForMonth,
        observeCategoriesUseCase(),
        formState,
        errorMessage,
    ) { values ->
        val month = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val budgets = values[1] as List<Budget>
        @Suppress("UNCHECKED_CAST")
        val categories = values[2] as List<Category>
        val form = values[3] as BudgetFormUiState
        val error = values[4] as String?
        // Phase 8B: `spent` comes from the server; no transactions needed here.
        val progressItems = calculateBudgetProgressUseCase(
            budgets = budgets,
            categories = categories,
        ).map {
            BudgetProgressUiModel(
                id = it.budget.id,
                categoryId = it.budget.categoryId,
                categoryName = it.categoryName,
                spent = it.spent.format(),
                limit = it.budget.limit.format(),
                remaining = it.remaining.format(),
                progress = it.progress,
                isOverBudget = it.isOverBudget,
            )
        }

        BudgetsUiState(
            isLoading = false,
            selectedMonth = month,
            budgets = progressItems,
            expenseCategories = categories
                .filter { it.type == TransactionType.EXPENSE }
                .map { BudgetCategoryOptionUiModel(id = it.id, name = it.name) },
            formState = form,
            errorMessage = error,
        )
    }
        .catch { throwable ->
            emit(
                BudgetsUiState(
                    isLoading = false,
                    selectedMonth = selectedMonth.value,
                    formState = formState.value,
                    errorMessage = throwable.message ?: "Unable to load budgets.",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BudgetsUiState(selectedMonth = selectedMonth.value),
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

    fun startCreateBudget() {
        formState.update { BudgetFormUiState(isVisible = true) }
    }

    fun startEditBudget(budget: BudgetProgressUiModel) {
        formState.update {
            BudgetFormUiState(
                isVisible = true,
                budgetId = budget.id,
                selectedCategoryId = budget.categoryId,
                limit = budget.limit.filter { char -> char.isDigit() || char == '.' },
            )
        }
    }

    fun dismissBudgetForm() {
        formState.update { BudgetFormUiState() }
    }

    fun selectCategory(categoryId: String) {
        formState.update { it.copy(selectedCategoryId = categoryId, categoryError = null) }
    }

    fun updateLimit(limit: String) {
        formState.update { it.copy(limit = limit, limitError = null) }
    }

    fun saveBudget() {
        viewModelScope.launch {
            val form = formState.value
            val limit = form.limit.toAmountOrNull()
            val categoryError = if (form.selectedCategoryId == null) "Choose a category" else null
            val limitError = when {
                form.limit.isBlank() -> "Enter a budget limit"
                limit == null -> "Enter a valid amount"
                limit.signum() <= 0 -> "Budget must be greater than zero"
                else -> null
            }

            if (categoryError != null || limitError != null) {
                formState.update {
                    it.copy(
                        categoryError = categoryError,
                        limitError = limitError,
                    )
                }
                return@launch
            }

            formState.update { it.copy(isSaving = true) }
            val budget = Budget(
                id = form.budgetId ?: UUID.randomUUID().toString(),
                categoryId = requireNotNull(form.selectedCategoryId),
                month = selectedMonth.value,
                limit = Money(amount = requireNotNull(limit), currency = "USD"),
                spent = Money.zero("USD"),
            )
            runCatching {
                if (form.isEditing) updateBudgetUseCase(budget) else addBudgetUseCase(budget)
            }.onSuccess {
                effectChannel.send(BudgetsEffect.ShowSnackbar(if (form.isEditing) "Budget updated" else "Budget created"))
                formState.update { BudgetFormUiState() }
            }.onFailure { throwable ->
                effectChannel.send(BudgetsEffect.ShowSnackbar(throwable.message ?: "Unable to save budget"))
                formState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteBudget(id: String) {
        viewModelScope.launch {
            runCatching { deleteBudgetUseCase(id) }
                .onSuccess { effectChannel.send(BudgetsEffect.ShowSnackbar("Budget deleted")) }
                .onFailure { throwable ->
                    effectChannel.send(BudgetsEffect.ShowSnackbar(throwable.message ?: "Unable to delete budget"))
                }
        }
    }

    private fun refreshData() {
        viewModelScope.launch {
            runCatching { refreshCategoriesUseCase() }
        }
        // Phase 8B: budgets (with the server's live `spent`) are downloaded per
        // month: again when the month changes or the user's data changes.
        viewModelScope.launch {
            combine(selectedMonth, observeDataChangesUseCase()) { month, _ -> month }
                .collectLatest { month ->
                    runCatching { refreshBudgetsUseCase(month) }
                        .onSuccess { errorMessage.update { null } }
                        .onFailure { throwable ->
                            errorMessage.update { throwable.message ?: "Unable to refresh budgets." }
                        }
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
