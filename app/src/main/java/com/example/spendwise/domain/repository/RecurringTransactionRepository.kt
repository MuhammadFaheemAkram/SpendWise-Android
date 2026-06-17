package com.example.spendwise.domain.repository

import com.example.spendwise.domain.model.RecurringTransaction
import kotlinx.coroutines.flow.Flow

interface RecurringTransactionRepository {
    fun observeRecurringTransactions(): Flow<List<RecurringTransaction>>
    fun observeEnabledRecurringTransactions(): Flow<List<RecurringTransaction>>
    suspend fun getRecurringTransaction(id: String): RecurringTransaction?
    suspend fun addRecurringTransaction(recurringTransaction: RecurringTransaction)
    suspend fun updateRecurringTransaction(recurringTransaction: RecurringTransaction)
    suspend fun deleteRecurringTransaction(id: String)
    suspend fun refreshRecurringTransactions()
}
