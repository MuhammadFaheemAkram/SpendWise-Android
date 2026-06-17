package com.example.spendwise.domain.usecase.budget

import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.model.BudgetProgress
import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class CalculateBudgetProgressUseCase @Inject constructor() {
    operator fun invoke(
        budgets: List<Budget>,
        categories: List<Category>,
        transactions: List<Transaction>,
        month: String,
    ): List<BudgetProgress> {
        val categoriesById = categories.associateBy { it.id }
        return budgets.map { budget ->
            val spentAmount = transactions
                .filter { transaction ->
                    transaction.type == TransactionType.EXPENSE &&
                        transaction.categoryId == budget.categoryId &&
                        transaction.date.toMonthKey() == month
                }
                .sumOf { it.amount.amount }
            val spent = Money(amount = spentAmount, currency = budget.limit.currency)
            val remaining = Money(
                amount = budget.limit.amount - spentAmount,
                currency = budget.limit.currency,
            )
            val progress = if (budget.limit.amount > 0.0) {
                (spentAmount / budget.limit.amount).toFloat()
            } else {
                0f
            }

            BudgetProgress(
                budget = budget.copy(spent = spent),
                categoryName = categoriesById[budget.categoryId]?.name ?: "Uncategorized",
                spent = spent,
                remaining = remaining,
                progress = progress,
                isOverBudget = spentAmount > budget.limit.amount,
            )
        }.sortedByDescending { it.progress }
    }

    private fun Long.toMonthKey(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(this))
}
