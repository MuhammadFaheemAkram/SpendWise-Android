package co.bitfuse.spendwise.domain.repository

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountBalance
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccounts(): Flow<List<Account>>

    /** Phase 8B: accounts with the SERVER's income, expenses and current balance. */
    fun observeAccountBalances(): Flow<List<AccountBalance>>
    suspend fun getAccount(id: String): Account?
    suspend fun addAccount(account: Account)
    suspend fun updateAccount(account: Account)
    suspend fun deleteAccount(id: String)
    suspend fun refreshAccounts()
}
