package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 8B: `spent` comes from the server; the use case only derives the
 * display values and sorts. (Adding up transactions is the server's job now,
 * tested in the API's tests/test_budgets.py.)
 */
class CalculateBudgetProgressUseCaseTest {
    private val useCase = CalculateBudgetProgressUseCase()
    private val categories = listOf(
        Category("cat-food", "Food", TransactionType.EXPENSE, "restaurant", "#2F855A"),
        Category("cat-bills", "Bills", TransactionType.EXPENSE, "receipt", "#C53030"),
    )

    private fun budget(id: String, categoryId: String, limit: String, spent: String) = Budget(
        id = id,
        categoryId = categoryId,
        month = "2026-11",
        limit = Money.of(limit, "USD"),
        spent = Money.of(spent, "USD"),
    )

    @Test
    fun overBudget() {
        val progress = useCase(listOf(budget("b1", "cat-food", "100", "120")), categories).single()

        assertEquals("Food", progress.categoryName)
        assertEquals(Money.of("-20.00", "USD"), progress.remaining)
        assertEquals(1.2f, progress.progress, 0.0f)
        assertTrue(progress.isOverBudget)
    }

    @Test
    fun mostUsedFirstAndUnknownCategory() {
        val result = useCase(
            listOf(
                budget("b1", "cat-food", "100", "10"),
                budget("b2", "cat-bills", "1450", "1200"),
                budget("b3", "cat-gone", "50", "0"),
            ),
            categories,
        )

        assertEquals(listOf("Bills", "Food", "Uncategorized"), result.map { it.categoryName })
        assertFalse(result.first().isOverBudget)
    }
}
