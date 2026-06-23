package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.TransactionDao
import co.bitfuse.spendwise.core.network.FinanceApiService
import co.bitfuse.spendwise.data.mapper.toCreateRequestDto
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.data.mapper.toUpdateRequestDto
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val apiService: FinanceApiService,
    private val demoDataSeeder: DemoDataSeeder,
) : TransactionRepository {
    override fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeTransactions().map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsByType(type: TransactionType): Flow<List<Transaction>> =
        transactionDao.observeTransactionsByType(type.name).map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsByCategory(categoryId: String): Flow<List<Transaction>> =
        transactionDao.observeTransactionsByCategory(categoryId).map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsForAccount(accountId: String): Flow<List<Transaction>> =
        transactionDao.observeTransactionsByAccount(accountId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTransaction(id: String): Transaction? =
        transactionDao.getTransaction(id)?.toDomain()

    override suspend fun addTransaction(transaction: Transaction) {
        apiService.createTransaction(transaction.toCreateRequestDto())
        transactionDao.insertTransaction(transaction.toEntity())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        apiService.updateTransaction(transaction.id, transaction.toUpdateRequestDto())
        transactionDao.updateTransaction(transaction.toEntity())
    }

    override suspend fun deleteTransaction(id: String) {
        apiService.deleteTransaction(id)
        transactionDao.deleteTransactionById(id)
    }

    override suspend fun refreshTransactions() {
        demoDataSeeder.seedIfNeeded()
        transactionDao.insertTransactions(apiService.getTransactions().map { it.toEntity() })
    }
}
