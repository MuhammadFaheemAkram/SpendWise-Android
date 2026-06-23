package co.bitfuse.spendwise.core.network

import co.bitfuse.spendwise.data.account.AccountDto
import co.bitfuse.spendwise.data.budget.BudgetDto
import co.bitfuse.spendwise.data.category.CategoryDto
import co.bitfuse.spendwise.data.transaction.CreateTransactionRequestDto
import co.bitfuse.spendwise.data.transaction.RecurringTransactionDto
import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.data.transaction.UpdateTransactionRequestDto

interface FinanceApiService {
    suspend fun getTransactions(): List<TransactionDto>
    suspend fun createTransaction(request: CreateTransactionRequestDto): TransactionDto
    suspend fun updateTransaction(id: String, request: UpdateTransactionRequestDto): TransactionDto
    suspend fun deleteTransaction(id: String)
    suspend fun getCategories(): List<CategoryDto>
    suspend fun getAccounts(): List<AccountDto>
    suspend fun getBudgets(): List<BudgetDto>
    suspend fun getRecurringTransactions(): List<RecurringTransactionDto>
}
