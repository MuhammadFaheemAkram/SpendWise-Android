package co.bitfuse.spendwise.feature.dashboard

import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.DashboardSummary
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import co.bitfuse.spendwise.domain.model.shareOf
import java.math.BigDecimal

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

fun CategorySpending.toUiModel(totalSpending: BigDecimal): CategorySpendingUiModel =
    CategorySpendingUiModel(
        categoryId = categoryId,
        categoryName = categoryName,
        amount = amount.format(),
        amountValue = amount.amount.toDouble(), // only used to size the chart
        colorHex = colorHex,
        percentage = amount.amount.shareOf(totalSpending),
    )

fun Transaction.toUiModel(
    categoriesById: Map<String, Category>,
    accountsById: Map<String, co.bitfuse.spendwise.domain.model.Account> = emptyMap(),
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
