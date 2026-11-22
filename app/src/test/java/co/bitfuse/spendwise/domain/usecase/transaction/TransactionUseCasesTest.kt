package co.bitfuse.spendwise.domain.usecase.transaction

import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionSortOption
import co.bitfuse.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class TransactionUseCasesTest {
    private val searchTransactionsUseCase = SearchTransactionsUseCase()
    private val filterTransactionsUseCase = FilterTransactionsUseCase()
    private val sortTransactionsUseCase = SortTransactionsUseCase()

    @Test
    fun searchTransactions_matchesTitleAndNote() {
        val transactions = listOf(
            testTransaction(id = "1", title = "Grocery market", note = null),
            testTransaction(id = "2", title = "Rent", note = "Apartment payment"),
            testTransaction(id = "3", title = "Salary", note = "Payroll"),
        )

        val titleMatches = searchTransactionsUseCase(transactions, "grocery")
        val noteMatches = searchTransactionsUseCase(transactions, "pay")

        assertEquals(listOf("1"), titleMatches.map { it.id })
        assertEquals(listOf("2", "3"), noteMatches.map { it.id })
    }

    @Test
    fun filterTransactions_appliesAllSelectedCriteria() {
        val transactions = listOf(
            testTransaction(
                id = "food-cash",
                type = TransactionType.EXPENSE,
                categoryId = "cat-food",
                accountId = "acct-cash",
                date = 100L,
            ),
            testTransaction(
                id = "food-bank",
                type = TransactionType.EXPENSE,
                categoryId = "cat-food",
                accountId = "acct-bank",
                date = 120L,
            ),
            testTransaction(
                id = "salary",
                type = TransactionType.INCOME,
                categoryId = "cat-salary",
                accountId = "acct-bank",
                date = 130L,
            ),
        )

        val filtered = filterTransactionsUseCase(
            transactions = transactions,
            type = TransactionType.EXPENSE,
            categoryId = "cat-food",
            accountId = "acct-cash",
            startDate = 90L,
            endDate = 110L,
        )

        assertEquals(listOf("food-cash"), filtered.map { it.id })
    }

    @Test
    fun sortTransactions_supportsNewestAndHighestAmount() {
        val transactions = listOf(
            testTransaction(id = "old-medium", amount = 50.0, date = 100L),
            testTransaction(id = "new-low", amount = 10.0, date = 300L),
            testTransaction(id = "middle-high", amount = 200.0, date = 200L),
        )

        val newest = sortTransactionsUseCase(transactions, TransactionSortOption.NEWEST)
        val highest = sortTransactionsUseCase(transactions, TransactionSortOption.HIGHEST_AMOUNT)

        assertEquals(listOf("new-low", "middle-high", "old-medium"), newest.map { it.id })
        assertEquals(listOf("middle-high", "old-medium", "new-low"), highest.map { it.id })
    }

    private fun testTransaction(
        id: String,
        title: String = "Transaction",
        amount: Double = 25.0,
        type: TransactionType = TransactionType.EXPENSE,
        categoryId: String = "cat-food",
        accountId: String = "acct-cash",
        date: Long = 1_780_272_000_000L,
        note: String? = null,
    ): Transaction = Transaction(
        id = id,
        title = title,
        amount = Money(amount = BigDecimal.valueOf(amount), currency = "USD"),
        type = type,
        categoryId = categoryId,
        accountId = accountId,
        date = date,
        note = note,
        createdAt = date,
        updatedAt = date,
    )
}
