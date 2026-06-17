package com.example.spendwise.domain.model

data class BudgetProgress(
    val budget: Budget,
    val categoryName: String,
    val spent: Money,
    val remaining: Money,
    val progress: Float,
    val isOverBudget: Boolean,
)
