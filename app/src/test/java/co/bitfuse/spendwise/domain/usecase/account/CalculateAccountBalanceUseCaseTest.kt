package co.bitfuse.spendwise.domain.usecase.account

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountType
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CalculateAccountBalanceUseCaseTest {
    private val useCase = CalculateAccountBalanceUseCase()

    @Test
    fun invoke_addsIncomeAndSubtractsExpensesFromStartingBalance() {
        val result = useCase(
            accounts = listOf(
                Account(
                    id = "acct-bank",
                    name = "Bank",
                    type = AccountType.BANK,
                    balance = Money(amount = BigDecimal("100.00"), currency = "USD"),
                ),
            ),
            transactions = listOf(
                testTransaction("income", TransactionType.INCOME, 250.0),
                testTransaction("expense", TransactionType.EXPENSE, 40.0),
            ),
        )

        val balance = result.single()

        assertEquals(BigDecimal("250.00"), balance.income.amount)
        assertEquals(BigDecimal("40.00"), balance.expenses.amount)
        assertEquals(BigDecimal("310.00"), balance.calculatedBalance.amount)
    }

    private fun testTransaction(
        id: String,
        type: TransactionType,
        amount: Double,
    ): Transaction = Transaction(
        id = id,
        title = id,
        amount = Money(amount = BigDecimal.valueOf(amount), currency = "USD"),
        type = type,
        categoryId = "cat-demo",
        accountId = "acct-bank",
        date = 1L,
        note = null,
        createdAt = 1L,
        updatedAt = 1L,
    )
}
