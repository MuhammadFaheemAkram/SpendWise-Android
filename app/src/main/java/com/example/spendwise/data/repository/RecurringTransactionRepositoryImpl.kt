package com.example.spendwise.data.repository

import com.example.spendwise.core.database.dao.RecurringTransactionDao
import com.example.spendwise.core.network.FinanceApiService
import com.example.spendwise.data.mapper.toDomain
import com.example.spendwise.data.mapper.toEntity
import com.example.spendwise.domain.model.RecurringTransaction
import com.example.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecurringTransactionRepositoryImpl @Inject constructor(
    private val recurringTransactionDao: RecurringTransactionDao,
    private val apiService: FinanceApiService,
    private val demoDataSeeder: DemoDataSeeder,
) : RecurringTransactionRepository {
    override fun observeRecurringTransactions(): Flow<List<RecurringTransaction>> =
        recurringTransactionDao.observeRecurringTransactions().map { entities -> entities.map { it.toDomain() } }

    override fun observeEnabledRecurringTransactions(): Flow<List<RecurringTransaction>> =
        recurringTransactionDao.observeEnabledRecurringTransactions().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getRecurringTransaction(id: String): RecurringTransaction? =
        recurringTransactionDao.getRecurringTransaction(id)?.toDomain()

    override suspend fun addRecurringTransaction(recurringTransaction: RecurringTransaction) {
        recurringTransactionDao.insertRecurringTransaction(recurringTransaction.toEntity())
    }

    override suspend fun updateRecurringTransaction(recurringTransaction: RecurringTransaction) {
        recurringTransactionDao.updateRecurringTransaction(recurringTransaction.toEntity())
    }

    override suspend fun deleteRecurringTransaction(id: String) {
        recurringTransactionDao.deleteRecurringTransactionById(id)
    }

    override suspend fun refreshRecurringTransactions() {
        demoDataSeeder.seedIfNeeded()
        recurringTransactionDao.insertRecurringTransactions(
            apiService.getRecurringTransactions().map { it.toEntity() },
        )
    }
}
