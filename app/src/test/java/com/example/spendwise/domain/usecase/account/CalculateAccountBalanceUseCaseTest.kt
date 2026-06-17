package com.example.spendwise.domain.usecase.account

import com.example.spendwise.domain.model.Account
import com.example.spendwise.domain.model.AccountType
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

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
                    balance = Money(amount = 100.0, currency = "USD"),
                ),
            ),
            transactions = listOf(
                testTransaction("income", TransactionType.INCOME, 250.0),
                testTransaction("expense", TransactionType.EXPENSE, 40.0),
            ),
        )

        val balance = result.single()

        assertEquals(250.0, balance.income.amount, 0.0)
        assertEquals(40.0, balance.expenses.amount, 0.0)
        assertEquals(310.0, balance.calculatedBalance.amount, 0.0)
    }

    private fun testTransaction(
        id: String,
        type: TransactionType,
        amount: Double,
    ): Transaction = Transaction(
        id = id,
        title = id,
        amount = Money(amount = amount, currency = "USD"),
        type = type,
        categoryId = "cat-demo",
        accountId = "acct-bank",
        date = 1L,
        note = null,
        createdAt = 1L,
        updatedAt = 1L,
    )
}
