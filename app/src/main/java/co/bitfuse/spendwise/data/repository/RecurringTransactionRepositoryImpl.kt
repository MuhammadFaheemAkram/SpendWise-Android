package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.RecurringTransactionDao
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.toCreateRequest
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.data.mapper.toUpdateRequest
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/**
 * Phase 8B: recurring rules live on the server, and the SERVER's scheduler
 * creates the transactions (every hour, idempotently, in the user's time
 * zone), even while the phone is off. The app's WorkManager "reminder"
 * (whose doWork() did nothing) is gone.
 */
class RecurringTransactionRepositoryImpl @Inject constructor(
    private val recurringTransactionDao: RecurringTransactionDao,
    private val api: SpendWiseApi,
    private val json: Json,
    private val dataChanges: DataChangesRepositoryImpl,
) : RecurringTransactionRepository {
    override fun observeRecurringTransactions(): Flow<List<RecurringTransaction>> =
        recurringTransactionDao.observeRecurringTransactions().map { entities -> entities.map { it.toDomain() } }

    override fun observeEnabledRecurringTransactions(): Flow<List<RecurringTransaction>> =
        recurringTransactionDao.observeEnabledRecurringTransactions().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getRecurringTransaction(id: String): RecurringTransaction? =
        recurringTransactionDao.getRecurringTransaction(id)?.toDomain()

    override suspend fun addRecurringTransaction(recurringTransaction: RecurringTransaction) {
        val created = apiCall(json) { api.createRecurringTransaction(recurringTransaction.toCreateRequest()) }
        recurringTransactionDao.insertRecurringTransaction(created.toEntity())
        dataChanges.markChanged() // a start date of today creates a transaction straight away
    }

    override suspend fun updateRecurringTransaction(recurringTransaction: RecurringTransaction) {
        val updated = apiCall(json) {
            api.updateRecurringTransaction(recurringTransaction.id, recurringTransaction.toUpdateRequest())
        }
        recurringTransactionDao.insertRecurringTransaction(updated.toEntity())
        dataChanges.markChanged()
    }

    override suspend fun deleteRecurringTransaction(id: String) {
        // The server keeps the transactions this rule already created.
        apiCall(json) { api.deleteRecurringTransaction(id) }
        recurringTransactionDao.deleteRecurringTransactionById(id)
        dataChanges.markChanged()
    }

    override suspend fun refreshRecurringTransactions() {
        val rules = apiCall(json) { api.getRecurringTransactions() }
        recurringTransactionDao.replaceAll(rules.map { it.toEntity() })
    }
}
