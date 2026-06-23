package co.bitfuse.spendwise.domain.usecase.account

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountBalance
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import javax.inject.Inject

class CalculateAccountBalanceUseCase @Inject constructor() {
    operator fun invoke(
        accounts: List<Account>,
        transactions: List<Transaction>,
    ): List<AccountBalance> = accounts.map { account ->
        val accountTransactions = transactions.filter { it.accountId == account.id }
        val income = accountTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount.amount }
        val expenses = accountTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount.amount }
        AccountBalance(
            account = account,
            calculatedBalance = Money(
                amount = account.balance.amount + income - expenses,
                currency = account.balance.currency,
            ),
            income = Money(amount = income, currency = account.balance.currency),
            expenses = Money(amount = expenses, currency = account.balance.currency),
        )
    }.sortedByDescending { it.calculatedBalance.amount }
}
