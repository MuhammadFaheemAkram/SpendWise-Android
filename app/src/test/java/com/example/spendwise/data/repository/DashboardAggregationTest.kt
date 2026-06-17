package com.example.spendwise.data.repository

import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardAggregationTest {
    @Test
    fun buildDashboardSummary_calculatesMonthlyTotalsAndTopCategory() {
        val summary = buildDashboardSummary(
            month = "2026-06",
            transactions = listOf(
                testTransaction(
                    id = "salary",
                    amount = 5_000.0,
                    type = TransactionType.INCOME,
                    categoryId = "cat-salary",
                    date = JUNE_01_2026,
                ),
                testTransaction(
                    id = "food",
                    amount = 400.0,
                    type = TransactionType.EXPENSE,
                    categoryId = "cat-food",
                    date = JUNE_01_2026 + DAY,
                ),
                testTransaction(
                    id = "transport",
                    amount = 150.0,
                    type = TransactionType.EXPENSE,
                    categoryId = "cat-transport",
                    date = JUNE_01_2026 + (2 * DAY),
                ),
                testTransaction(
                    id = "old-food",
                    amount = 1_000.0,
                    type = TransactionType.EXPENSE,
                    categoryId = "cat-food",
                    date = MAY_01_2026,
                ),
            ),
            budgets = listOf(
                Budget(
                    id = "budget-food",
                    categoryId = "cat-food",
                    month = "2026-06",
                    limit = Money(amount = 1_000.0, currency = "USD"),
                    spent = Money(amount = 400.0, currency = "USD"),
                ),
            ),
            categories = testCategories(),
        )

        assertEquals(5_000.0, summary.totalIncome.amount, 0.0)
        assertEquals(550.0, summary.totalExpense.amount, 0.0)
        assertEquals(4_450.0, summary.balance.amount, 0.0)
        assertEquals(450.0, summary.remainingBudget.amount, 0.0)
        assertEquals("Food", summary.topCategoryName)
        assertEquals(listOf("transport", "food", "salary"), summary.recentTransactions.map { it.id })
    }

    @Test
    fun spendingByCategory_groupsExpenseTransactionsOnly() {
        val spending = listOf(
            testTransaction(
                id = "food-1",
                amount = 100.0,
                type = TransactionType.EXPENSE,
                categoryId = "cat-food",
            ),
            testTransaction(
                id = "food-2",
                amount = 60.0,
                type = TransactionType.EXPENSE,
                categoryId = "cat-food",
            ),
            testTransaction(
                id = "salary",
                amount = 2_000.0,
                type = TransactionType.INCOME,
                categoryId = "cat-salary",
            ),
        ).spendingByCategory(testCategories())

        assertEquals(1, spending.size)
        assertEquals("Food", spending.single().categoryName)
        assertEquals(160.0, spending.single().amount.amount, 0.0)
    }

    private fun testCategories(): List<Category> = listOf(
        Category("cat-food", "Food", TransactionType.EXPENSE, "restaurant", "#2F855A", true),
        Category("cat-transport", "Transport", TransactionType.EXPENSE, "car", "#2B6CB0", true),
        Category("cat-salary", "Salary", TransactionType.INCOME, "work", "#047857", true),
    )

    private fun testTransaction(
        id: String,
        amount: Double,
        type: TransactionType,
        categoryId: String,
        date: Long = JUNE_01_2026,
    ): Transaction = Transaction(
        id = id,
        title = id,
        amount = Money(amount = amount, currency = "USD"),
        type = type,
        categoryId = categoryId,
        accountId = "acct-cash",
        date = date,
        note = null,
        createdAt = date,
        updatedAt = date,
    )

    private companion object {
        const val DAY = 86_400_000L
        const val MAY_01_2026 = 1_777_593_600_000L
        const val JUNE_01_2026 = 1_780_272_000_000L
    }
}
