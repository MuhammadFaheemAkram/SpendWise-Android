package com.example.spendwise.domain.model

data class DashboardSummary(
    val totalIncome: Money,
    val totalExpense: Money,
    val balance: Money,
    val remainingBudget: Money,
    val topCategoryName: String?,
    val recentTransactions: List<Transaction>,
)
