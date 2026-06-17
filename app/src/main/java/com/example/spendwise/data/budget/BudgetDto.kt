package com.example.spendwise.data.budget

data class BudgetDto(
    val id: String,
    val categoryId: String,
    val month: String,
    val limitAmount: Double,
    val spentAmount: Double,
    val currency: String,
)
