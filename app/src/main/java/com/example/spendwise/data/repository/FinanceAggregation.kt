package com.example.spendwise.data.repository

import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.model.DashboardSummary
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.MonthlyReport
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val monthFormatter = SimpleDateFormat("yyyy-MM", Locale.US)

internal fun Long.toMonthKey(): String = monthFormatter.format(Date(this))

internal fun List<Transaction>.forMonth(month: String): List<Transaction> =
    filter { it.date.toMonthKey() == month }

internal fun buildDashboardSummary(
    month: String,
    transactions: List<Transaction>,
    budgets: List<Budget>,
    categories: List<Category>,
): DashboardSummary {
    val monthTransactions = transactions.forMonth(month)
    val totalIncome = monthTransactions.totalForType(TransactionType.INCOME)
    val totalExpense = monthTransactions.totalForType(TransactionType.EXPENSE)
    val currency = totalIncome.currency
    val budgetLimit = budgets
        .filter { it.month == month }
        .sumOf { it.limit.amount }
    val remainingBudget = Money(
        amount = budgetLimit - totalExpense.amount,
        currency = currency,
    )
    val spendingByCategory = monthTransactions.spendingByCategory(categories)

    return DashboardSummary(
        totalIncome = totalIncome,
        totalExpense = totalExpense,
        balance = totalIncome - totalExpense,
        remainingBudget = remainingBudget,
        topCategoryName = spendingByCategory.maxByOrNull { it.amount.amount }?.categoryName,
        recentTransactions = monthTransactions.sortedByDescending { it.date }.take(5),
    )
}

internal fun buildMonthlyReport(
    month: String,
    transactions: List<Transaction>,
    categories: List<Category>,
): MonthlyReport {
    val monthTransactions = transactions.forMonth(month)
    val totalIncome = monthTransactions.totalForType(TransactionType.INCOME)
    val totalExpense = monthTransactions.totalForType(TransactionType.EXPENSE)
    val spendingByCategory = monthTransactions.spendingByCategory(categories)

    return MonthlyReport(
        month = month,
        totalIncome = totalIncome,
        totalExpense = totalExpense,
        netBalance = totalIncome - totalExpense,
        spendingByCategory = spendingByCategory,
        topSpendingCategory = spendingByCategory.maxByOrNull { it.amount.amount },
        highestTransaction = monthTransactions.maxByOrNull { it.amount.amount },
    )
}

internal fun List<Transaction>.totalForType(type: TransactionType): Money {
    val currency = firstOrNull()?.amount?.currency ?: "USD"
    return Money(
        amount = filter { it.type == type }.sumOf { it.amount.amount },
        currency = currency,
    )
}

internal fun List<Transaction>.spendingByCategory(categories: List<Category>): List<CategorySpending> {
    val categoryById = categories.associateBy { it.id }
    val currency = firstOrNull()?.amount?.currency ?: "USD"

    return filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.categoryId }
        .map { (categoryId, transactions) ->
            val category = categoryById[categoryId]
            CategorySpending(
                categoryId = categoryId,
                categoryName = category?.name ?: "Uncategorized",
                amount = Money(
                    amount = transactions.sumOf { it.amount.amount },
                    currency = currency,
                ),
                colorHex = category?.colorHex ?: "#64748B",
            )
        }
        .sortedByDescending { it.amount.amount }
}
