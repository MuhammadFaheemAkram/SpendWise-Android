package com.example.spendwise.data.repository

import com.example.spendwise.core.database.dao.TransactionDao
import com.example.spendwise.core.network.FinanceApiService
import com.example.spendwise.data.mapper.toCreateRequestDto
import com.example.spendwise.data.mapper.toDomain
import com.example.spendwise.data.mapper.toEntity
import com.example.spendwise.data.mapper.toUpdateRequestDto
import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.domain.repository.TransactionRepository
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
