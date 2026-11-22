package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.AccountDao
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.data.mapper.toBalance
import co.bitfuse.spendwise.data.mapper.toRequest
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountBalance
import co.bitfuse.spendwise.domain.repository.AccountRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** Phase 8A: server first, Room as the cache (see CategoryRepositoryImpl for the pattern). */
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val api: SpendWiseApi,
    private val json: Json,
    private val dataChanges: DataChangesRepositoryImpl,
) : AccountRepository {
    override fun observeAccounts(): Flow<List<Account>> =
        accountDao.observeAccounts().map { entities -> entities.map { it.toDomain() } }

    override fun observeAccountBalances(): Flow<List<AccountBalance>> =
        accountDao.observeAccounts().map { entities -> entities.map { it.toBalance() } }

    override suspend fun getAccount(id: String): Account? =
        accountDao.getAccount(id)?.toDomain()

    override suspend fun addAccount(account: Account) {
        val created = apiCall(json) { api.createAccount(account.toRequest()) }
        accountDao.insertAccount(created.toEntity())
        dataChanges.markChanged()
    }

    override suspend fun updateAccount(account: Account) {
        val updated = apiCall(json) { api.updateAccount(account.id, account.toRequest()) }
        accountDao.insertAccount(updated.toEntity())
        dataChanges.markChanged() // e.g. a new opening balance changes totals
    }

    override suspend fun deleteAccount(id: String) {
        apiCall(json) { api.deleteAccount(id) } // 409 from the server while transactions use it
        accountDao.deleteAccountById(id)
        dataChanges.markChanged()
    }

    override suspend fun refreshAccounts() {
        val accounts = apiCall(json) { api.getAccounts() }
        accountDao.replaceAll(accounts.map { it.toEntity() })
    }
}
