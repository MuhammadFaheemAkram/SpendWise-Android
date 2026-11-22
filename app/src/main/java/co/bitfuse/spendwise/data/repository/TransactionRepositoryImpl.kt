package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.TransactionDao
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.data.mapper.toRequest
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** Phase 8A: server first, Room as the cache (see CategoryRepositoryImpl for the pattern). */
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val api: SpendWiseApi,
    private val json: Json,
    private val dataChanges: DataChangesRepositoryImpl,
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
        // Before Phase 8 the fake API's answer was IGNORED, so the phone and the
        // "server" had different ids for the same transaction. Now the server's
        // answer (with its id) is what goes into the cache.
        val created = apiCall(json) { api.createTransaction(transaction.toRequest()) }
        transactionDao.insertTransaction(created.toEntity())
        dataChanges.markChanged() // dashboard, budgets, reports, balances must re-ask the server
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        val updated = apiCall(json) { api.updateTransaction(transaction.id, transaction.toRequest()) }
        transactionDao.insertTransaction(updated.toEntity())
        dataChanges.markChanged()
    }

    override suspend fun deleteTransaction(id: String) {
        apiCall(json) { api.deleteTransaction(id) }
        transactionDao.deleteTransactionById(id)
        dataChanges.markChanged()
    }

    /**
     * Download EVERY transaction, page by page (the API returns at most 100
     * per request), then replace the cache. Since Phase 8B the totals come
     * from the server; the full cache is still what the Transactions screen
     * filters, searches and sorts OFFLINE. (For very long histories, switch
     * to the API's server-side filters and pages instead.)
     */
    override suspend fun refreshTransactions() {
        val all = mutableListOf<TransactionDto>()
        var offset = 0
        while (true) {
            val page = apiCall(json) { api.getTransactions(limit = PAGE_SIZE, offset = offset) }
            all.addAll(page.items)
            offset += page.items.size
            if (page.items.isEmpty() || offset >= page.total) break
        }
        transactionDao.replaceAll(all.map { it.toEntity() })
    }

    private companion object {
        const val PAGE_SIZE = 100 // the API's maximum `limit`
    }
}
