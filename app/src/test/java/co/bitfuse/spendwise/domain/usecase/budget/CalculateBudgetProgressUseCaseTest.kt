package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalculateBudgetProgressUseCaseTest {
    private val useCase = CalculateBudgetProgressUseCase()

    @Test
    fun invoke_calculatesSpentRemainingAndOverBudgetState() {
        val result = useCase(
            budgets = listOf(
                Budget(
                    id = "budget-food",
                    categoryId = "cat-food",
                    month = "2026-06",
                    limit = Money(amount = BigDecimal("100.00"), currency = "USD"),
                    spent = Money.zero("USD"),
                ),
            ),
            categories = listOf(
                Category("cat-food", "Food", TransactionType.EXPENSE, "restaurant", "#2F855A"),
            ),
            transactions = listOf(
                testTransaction("txn-1", "cat-food", 80.0, JUNE_01_2026),
                testTransaction("txn-2", "cat-food", 40.0, JUNE_01_2026 + DAY),
                testTransaction("txn-old", "cat-food", 500.0, MAY_01_2026),
            ),
            month = "2026-06",
        )

        val progress = result.single()

        assertEquals("Food", progress.categoryName)
        assertEquals(BigDecimal("120.00"), progress.spent.amount)
        assertEquals(BigDecimal("-20.00"), progress.remaining.amount)
        assertEquals(1.2f, progress.progress, 0.0f)
        assertTrue(progress.isOverBudget)
    }

    private fun testTransaction(
        id: String,
        categoryId: String,
        amount: Double,
        date: Long,
    ): Transaction = Transaction(
        id = id,
        title = id,
        amount = Money(amount = BigDecimal.valueOf(amount), currency = "USD"),
        type = TransactionType.EXPENSE,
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
