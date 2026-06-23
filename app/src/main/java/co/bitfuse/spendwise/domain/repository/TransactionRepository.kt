package co.bitfuse.spendwise.domain.repository

import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactions(): Flow<List<Transaction>>
    fun observeTransactionsByType(type: TransactionType): Flow<List<Transaction>>
    fun observeTransactionsByCategory(categoryId: String): Flow<List<Transaction>>
    fun observeTransactionsForAccount(accountId: String): Flow<List<Transaction>>
    suspend fun getTransaction(id: String): Transaction?
    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(id: String)
    suspend fun refreshTransactions()
}
