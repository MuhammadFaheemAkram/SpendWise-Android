package co.bitfuse.spendwise.data.report

import co.bitfuse.spendwise.data.transaction.TransactionDto
import kotlinx.serialization.Serializable

/** One slice of "spending by category" (dashboard and monthly report). */
@Serializable
data class CategorySpendingDto(
    val categoryId: String,
    val categoryName: String,
    val colorHex: String,
    val amount: String,
    val percentage: Float,
    val transactionCount: Int,
)

/** GET /dashboard?month=2026-11: the whole Dashboard screen in one response. */
@Serializable
data class DashboardDto(
    val month: String,
    val currency: String,
    val totalIncome: String,
    val totalExpense: String,
    val netBalance: String,
    val budgetLimit: String,
    val budgetSpent: String,
    val remainingBudget: String,
    val topCategoryName: String? = null,
    val spendingByCategory: List<CategorySpendingDto>,
    val recentTransactions: List<TransactionDto>,
)

/** GET /reports/monthly?month=2026-11 */
@Serializable
data class MonthlyReportDto(
    val month: String,
    val currency: String,
    val totalIncome: String,
    val totalExpense: String,
    val netBalance: String,
    val transactionCount: Int,
    val spendingByCategory: List<CategorySpendingDto>,
    val topSpendingCategory: CategorySpendingDto? = null,
    val highestTransaction: TransactionDto? = null,
)
