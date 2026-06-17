package com.example.spendwise.domain.model

data class MonthlyReport(
    val month: String,
    val totalIncome: Money,
    val totalExpense: Money,
    val netBalance: Money,
    val spendingByCategory: List<CategorySpending>,
    val topSpendingCategory: CategorySpending?,
    val highestTransaction: Transaction?,
)
