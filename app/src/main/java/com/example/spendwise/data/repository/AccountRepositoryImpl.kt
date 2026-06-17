package com.example.spendwise.data.repository

import com.example.spendwise.core.database.dao.AccountDao
import com.example.spendwise.core.network.FinanceApiService
import com.example.spendwise.data.mapper.toDomain
import com.example.spendwise.data.mapper.toEntity
import com.example.spendwise.domain.model.Account
import com.example.spendwise.domain.repository.AccountRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val apiService: FinanceApiService,
) : AccountRepository {
    override fun observeAccounts(): Flow<List<Account>> =
        accountDao.observeAccounts().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getAccount(id: String): Account? =
        accountDao.getAccount(id)?.toDomain()

    override suspend fun addAccount(account: Account) {
        accountDao.insertAccount(account.toEntity())
    }

    override suspend fun updateAccount(account: Account) {
        accountDao.updateAccount(account.toEntity())
    }

    override suspend fun deleteAccount(id: String) {
        val usageCount = accountDao.getTransactionUsageCount(id) +
            accountDao.getRecurringUsageCount(id)
        require(usageCount == 0) {
            "Account cannot be deleted while it is in use."
        }
        accountDao.deleteAccountById(id)
    }

    override suspend fun refreshAccounts() {
        accountDao.insertAccounts(apiService.getAccounts().map { it.toEntity() })
    }
}
