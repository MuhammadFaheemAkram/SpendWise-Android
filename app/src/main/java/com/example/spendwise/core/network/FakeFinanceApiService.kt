package com.example.spendwise.core.network

import com.example.spendwise.data.account.AccountDto
import com.example.spendwise.data.budget.BudgetDto
import com.example.spendwise.data.category.CategoryDto
import com.example.spendwise.data.transaction.CreateTransactionRequestDto
import com.example.spendwise.data.transaction.RecurringTransactionDto
import com.example.spendwise.data.transaction.TransactionDto
import com.example.spendwise.data.transaction.UpdateTransactionRequestDto
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

@Singleton
class FakeFinanceApiService @Inject constructor() : FinanceApiService {
    var simulateErrors: Boolean = false

    private val transactions = demoTransactionDtos().toMutableList()
    private val categories = demoCategoryDtos()
    private val accounts = demoAccountDtos()
    private val budgets = demoBudgetDtos()
    private val recurringTransactions = demoRecurringTransactionDtos()

    override suspend fun getTransactions(): List<TransactionDto> = respond {
        transactions.toList()
    }

    override suspend fun createTransaction(request: CreateTransactionRequestDto): TransactionDto = respond {
        val now = System.currentTimeMillis()
        val transaction = TransactionDto(
            id = "remote-${now}",
            title = request.title,
            amount = request.amount,
            currency = request.currency,
            type = request.type,
            categoryId = request.categoryId,
            accountId = request.accountId,
            date = request.date,
            note = request.note,
            createdAt = now,
            updatedAt = now,
        )
        transactions.add(transaction)
        transaction
    }

    override suspend fun updateTransaction(
        id: String,
        request: UpdateTransactionRequestDto,
    ): TransactionDto = respond {
        val existing = transactions.firstOrNull { it.id == id }
        val updated = existing?.copy(
            title = request.title,
            amount = request.amount,
            currency = request.currency,
            type = request.type,
            categoryId = request.categoryId,
            accountId = request.accountId,
            date = request.date,
            note = request.note,
            updatedAt = System.currentTimeMillis(),
        ) ?: TransactionDto(
            id = id,
            title = request.title,
            amount = request.amount,
            currency = request.currency,
            type = request.type,
            categoryId = request.categoryId,
            accountId = request.accountId,
            date = request.date,
            note = request.note,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        val index = transactions.indexOfFirst { it.id == id }
        if (index >= 0) {
            transactions[index] = updated
        } else {
            transactions.add(updated)
        }
        updated
    }

    override suspend fun deleteTransaction(id: String): Unit = respond {
        transactions.removeAll { it.id == id }
    }

    override suspend fun getCategories(): List<CategoryDto> = respond {
        categories
    }

    override suspend fun getAccounts(): List<AccountDto> = respond {
        accounts
    }

    override suspend fun getBudgets(): List<BudgetDto> = respond {
        budgets
    }

    override suspend fun getRecurringTransactions(): List<RecurringTransactionDto> = respond {
        recurringTransactions
    }

    private suspend fun <T> respond(block: () -> T): T {
        delay(DEMO_NETWORK_DELAY_MS)
        if (simulateErrors) error("Simulated SpendWise API error.")
        return block()
    }

    private companion object {
        const val DEMO_NETWORK_DELAY_MS = 350L
    }
}
