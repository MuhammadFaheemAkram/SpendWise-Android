package com.example.spendwise.domain.usecase.report

import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.MonthlyReport
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportUseCasesTest {
    @Test
    fun generateMonthlyReport_returnsMonthlyAnalytics() = runTest {
        val repository = FakeReportRepository()
        val useCase = GenerateMonthlyReportUseCase(repository)

        val report = useCase("2026-06").first()

        assertEquals("2026-06", report.month)
        assertEquals(4_000.0, report.totalIncome.amount, 0.0)
        assertEquals(950.0, report.totalExpense.amount, 0.0)
        assertEquals(3_050.0, report.netBalance.amount, 0.0)
        assertEquals("Food", report.topSpendingCategory?.categoryName)
        assertEquals("rent", report.highestTransaction?.id)
    }

    @Test
    fun calculateIncomeVsExpense_returnsRepositoryTotals() = runTest {
        val repository = FakeReportRepository()
        val useCase = CalculateIncomeVsExpenseUseCase(repository)

        val totals = useCase("2026-06").first()

        assertEquals(4_000.0, totals.first.amount, 0.0)
        assertEquals(950.0, totals.second.amount, 0.0)
    }

    @Test
    fun calculateSpendingByCategory_returnsOrderedSpending() = runTest {
        val repository = FakeReportRepository()
        val useCase = CalculateSpendingByCategoryUseCase(repository)

        val spending = useCase("2026-06").first()

        assertEquals(listOf("Food", "Bills"), spending.map { it.categoryName })
        assertEquals(500.0, spending.first().amount.amount, 0.0)
    }

    private class FakeReportRepository : ReportRepository {
        private val spending = listOf(
            CategorySpending(
                categoryId = "cat-food",
                categoryName = "Food",
                amount = Money(amount = 500.0, currency = "USD"),
                colorHex = "#2F855A",
            ),
            CategorySpending(
                categoryId = "cat-bills",
                categoryName = "Bills",
                amount = Money(amount = 450.0, currency = "USD"),
                colorHex = "#B45309",
            ),
        )
        private val income = Money(amount = 4_000.0, currency = "USD")
        private val expense = Money(amount = 950.0, currency = "USD")
        private val report = MonthlyReport(
            month = "2026-06",
            totalIncome = income,
            totalExpense = expense,
            netBalance = Money(amount = 3_050.0, currency = "USD"),
            spendingByCategory = spending,
            topSpendingCategory = spending.first(),
            highestTransaction = Transaction(
                id = "rent",
                title = "Rent",
                amount = Money(amount = 900.0, currency = "USD"),
                type = TransactionType.EXPENSE,
                categoryId = "cat-bills",
                accountId = "acct-bank",
                date = 1_780_272_000_000L,
                note = null,
                createdAt = 1_780_272_000_000L,
                updatedAt = 1_780_272_000_000L,
            ),
        )

        override fun observeMonthlyReport(month: String): Flow<MonthlyReport> =
            MutableStateFlow(report.copy(month = month))

        override fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>> =
            MutableStateFlow(spending)

        override fun observeIncomeVsExpense(month: String): Flow<Pair<Money, Money>> =
            MutableStateFlow(income to expense)
    }
}
