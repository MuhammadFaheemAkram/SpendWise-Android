package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.data.report.CategorySpendingDto
import co.bitfuse.spendwise.data.report.DashboardDto
import co.bitfuse.spendwise.data.report.MonthlyReportDto
import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.DashboardSummary
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.MonthlyReport

/** Phase 8B: the server's calculated numbers -> the app's existing domain models. */

fun CategorySpendingDto.toDomain(currency: String): CategorySpending = CategorySpending(
    categoryId = categoryId,
    categoryName = categoryName,
    amount = Money.of(amount, currency),
    colorHex = colorHex,
)

fun DashboardDto.toDomain(): DashboardSummary = DashboardSummary(
    totalIncome = Money.of(totalIncome, currency),
    totalExpense = Money.of(totalExpense, currency),
    balance = Money.of(netBalance, currency),
    // The server's rule: budget limits minus spending in BUDGETED categories
    // (the old app subtracted ALL expenses, budgeted or not).
    remainingBudget = Money.of(remainingBudget, currency),
    topCategoryName = topCategoryName,
    recentTransactions = recentTransactions.map { it.toEntity().toDomain() },
)

fun DashboardDto.spendingDomain(): List<CategorySpending> = spendingByCategory.map { it.toDomain(currency) }

fun MonthlyReportDto.toDomain(): MonthlyReport = MonthlyReport(
    month = month,
    totalIncome = Money.of(totalIncome, currency),
    totalExpense = Money.of(totalExpense, currency),
    netBalance = Money.of(netBalance, currency),
    spendingByCategory = spendingByCategory.map { it.toDomain(currency) },
    topSpendingCategory = topSpendingCategory?.toDomain(currency),
    highestTransaction = highestTransaction?.toEntity()?.toDomain(),
)

/** What a screen shows before the first answer for that month has arrived. */
fun emptyDashboard(currency: String = "USD"): DashboardSummary = DashboardSummary(
    totalIncome = Money.zero(currency),
    totalExpense = Money.zero(currency),
    balance = Money.zero(currency),
    remainingBudget = Money.zero(currency),
    topCategoryName = null,
    recentTransactions = emptyList(),
)

fun emptyMonthlyReport(month: String, currency: String = "USD"): MonthlyReport = MonthlyReport(
    month = month,
    totalIncome = Money.zero(currency),
    totalExpense = Money.zero(currency),
    netBalance = Money.zero(currency),
    spendingByCategory = emptyList(),
    topSpendingCategory = null,
    highestTransaction = null,
)
