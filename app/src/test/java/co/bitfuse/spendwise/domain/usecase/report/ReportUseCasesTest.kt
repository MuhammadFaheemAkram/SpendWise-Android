package co.bitfuse.spendwise.domain.usecase.report

import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.MonthlyReport
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ReportUseCasesTest {
    @Test
    fun generateMonthlyReport_returnsMonthlyAnalytics() = runTest {
        val repository = FakeReportRepository()
        val useCase = GenerateMonthlyReportUseCase(repository)

        val report = useCase("2026-06").first()

        assertEquals("2026-06", report.month)
        assertEquals(BigDecimal("4000.00"), report.totalIncome.amount)
        assertEquals(BigDecimal("950.00"), report.totalExpense.amount)
        assertEquals(BigDecimal("3050.00"), report.netBalance.amount)
        assertEquals("Food", report.topSpendingCategory?.categoryName)
        assertEquals("rent", report.highestTransaction?.id)
    }

    @Test
    fun calculateIncomeVsExpense_returnsRepositoryTotals() = runTest {
        val repository = FakeReportRepository()
        val useCase = CalculateIncomeVsExpenseUseCase(repository)

        val totals = useCase("2026-06").first()

        assertEquals(BigDecimal("4000.00"), totals.first.amount)
        assertEquals(BigDecimal("950.00"), totals.second.amount)
    }

    @Test
    fun calculateSpendingByCategory_returnsOrderedSpending() = runTest {
        val repository = FakeReportRepository()
        val useCase = CalculateSpendingByCategoryUseCase(repository)

        val spending = useCase("2026-06").first()

        assertEquals(listOf("Food", "Bills"), spending.map { it.categoryName })
        assertEquals(BigDecimal("500.00"), spending.first().amount.amount)
    }

    private class FakeReportRepository : ReportRepository {
        private val spending = listOf(
            CategorySpending(
                categoryId = "cat-food",
                categoryName = "Food",
                amount = Money(amount = BigDecimal("500.00"), currency = "USD"),
                colorHex = "#2F855A",
            ),
            CategorySpending(
                categoryId = "cat-bills",
                categoryName = "Bills",
                amount = Money(amount = BigDecimal("450.00"), currency = "USD"),
                colorHex = "#B45309",
            ),
        )
        private val income = Money(amount = BigDecimal("4000.00"), currency = "USD")
        private val expense = Money(amount = BigDecimal("950.00"), currency = "USD")
        private val report = MonthlyReport(
            month = "2026-06",
            totalIncome = income,
            totalExpense = expense,
            netBalance = Money(amount = BigDecimal("3050.00"), currency = "USD"),
            spendingByCategory = spending,
            topSpendingCategory = spending.first(),
            highestTransaction = Transaction(
                id = "rent",
                title = "Rent",
                amount = Money(amount = BigDecimal("900.00"), currency = "USD"),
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

        override suspend fun refreshMonthlyReport(month: String) = Unit
    }
}
