package com.example.spendwise.feature.dashboard

import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.model.DashboardSummary
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val monthLabelFormatter = SimpleDateFormat("MMMM yyyy", Locale.US)
private val transactionDateFormatter = SimpleDateFormat("MMM d", Locale.US)

fun String.toReadableMonth(): String =
    runCatching {
        val parsed = SimpleDateFormat("yyyy-MM", Locale.US).parse(this)
        monthLabelFormatter.format(requireNotNull(parsed))
    }.getOrDefault(this)

fun DashboardSummary.toUiModel(categories: List<Category>): DashboardSummaryUiModel {
    val categoryById = categories.associateBy { it.id }
    return DashboardSummaryUiModel(
        totalIncome = totalIncome.format(),
        totalExpense = totalExpense.format(),
        balance = balance.format(),
        remainingBudget = remainingBudget.format(),
        topCategoryName = topCategoryName ?: "No spending yet",
        recentTransactions = recentTransactions.map { it.toUiModel(categoriesById = categoryById) },
    )
}

fun CategorySpending.toUiModel(totalSpending: Double): CategorySpendingUiModel =
    CategorySpendingUiModel(
        categoryId = categoryId,
        categoryName = categoryName,
        amount = amount.format(),
        amountValue = amount.amount,
        colorHex = colorHex,
        percentage = if (totalSpending > 0.0) (amount.amount / totalSpending).toFloat() else 0f,
    )

fun Transaction.toUiModel(
    categoriesById: Map<String, Category>,
    accountsById: Map<String, com.example.spendwise.domain.model.Account> = emptyMap(),
): TransactionUiModel {
    val categoryName = categoriesById[categoryId]?.name ?: "Uncategorized"
    val accountName = accountsById[accountId]?.name
    val dateText = transactionDateFormatter.format(Date(date))
    val prefix = if (type == TransactionType.INCOME) "+" else "-"
    return TransactionUiModel(
        id = id,
        title = title,
        subtitle = listOfNotNull(categoryName, accountName, dateText).joinToString(" • "),
        amount = "$prefix${amount.format()}",
        isIncome = type == TransactionType.INCOME,
    )
}

fun Money.format(): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    formatter.currency = java.util.Currency.getInstance(currency)
    return formatter.format(amount)
}
