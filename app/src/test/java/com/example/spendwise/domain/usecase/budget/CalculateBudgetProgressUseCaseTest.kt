package com.example.spendwise.domain.usecase.budget

import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
                    limit = Money(amount = 100.0, currency = "USD"),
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
        assertEquals(120.0, progress.spent.amount, 0.0)
        assertEquals(-20.0, progress.remaining.amount, 0.0)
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
        amount = Money(amount = amount, currency = "USD"),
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
