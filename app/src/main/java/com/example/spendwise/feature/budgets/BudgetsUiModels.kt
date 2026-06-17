package com.example.spendwise.feature.budgets

data class BudgetsUiState(
    val isLoading: Boolean = true,
    val selectedMonth: String = "",
    val budgets: List<BudgetProgressUiModel> = emptyList(),
    val expenseCategories: List<BudgetCategoryOptionUiModel> = emptyList(),
    val formState: BudgetFormUiState = BudgetFormUiState(),
    val errorMessage: String? = null,
)

data class BudgetProgressUiModel(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val spent: String,
    val limit: String,
    val remaining: String,
    val progress: Float,
    val isOverBudget: Boolean,
)

data class BudgetCategoryOptionUiModel(
    val id: String,
    val name: String,
)

data class BudgetFormUiState(
    val isVisible: Boolean = false,
    val budgetId: String? = null,
    val selectedCategoryId: String? = null,
    val limit: String = "",
    val categoryError: String? = null,
    val limitError: String? = null,
    val isSaving: Boolean = false,
) {
    val isEditing: Boolean
        get() = budgetId != null
}

sealed interface BudgetsEffect {
    data class ShowSnackbar(val message: String) : BudgetsEffect
}
