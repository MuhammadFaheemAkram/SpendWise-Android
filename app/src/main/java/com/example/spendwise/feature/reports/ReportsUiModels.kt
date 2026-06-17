package com.example.spendwise.feature.reports

data class ReportsUiState(
    val isLoading: Boolean = true,
    val selectedMonth: String = "",
    val totalIncome: String = "$0.00",
    val totalExpense: String = "$0.00",
    val netBalance: String = "$0.00",
    val topCategory: String = "No spending",
    val highestTransaction: String = "No transactions",
    val spendingByCategory: List<ReportCategorySpendingUiModel> = emptyList(),
    val errorMessage: String? = null,
)

data class ReportCategorySpendingUiModel(
    val categoryName: String,
    val amount: String,
    val amountValue: Double,
    val colorHex: String,
    val percentage: Float,
)

sealed interface ReportsEffect {
    data class ShowSnackbar(val message: String) : ReportsEffect
}
