package com.example.spendwise.feature.dashboard

data class DashboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedMonth: String = "",
    val summary: DashboardSummaryUiModel? = null,
    val spendingByCategory: List<CategorySpendingUiModel> = emptyList(),
    val errorMessage: String? = null,
)

data class DashboardSummaryUiModel(
    val totalIncome: String,
    val totalExpense: String,
    val balance: String,
    val remainingBudget: String,
    val topCategoryName: String,
    val recentTransactions: List<TransactionUiModel>,
)

data class CategorySpendingUiModel(
    val categoryId: String,
    val categoryName: String,
    val amount: String,
    val amountValue: Double,
    val colorHex: String,
    val percentage: Float,
)

data class TransactionUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val isIncome: Boolean,
)
