package co.bitfuse.spendwise.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import co.bitfuse.spendwise.core.database.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY name ASC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccount(id: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<AccountEntity>)

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteAccountById(id: String)

    @Query("SELECT COUNT(*) FROM transactions WHERE accountId = :id")
    suspend fun getTransactionUsageCount(id: String): Int

    @Query("SELECT COUNT(*) FROM recurring_transactions WHERE accountId = :id")
    suspend fun getRecurringUsageCount(id: String): Int

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()

    /**
     * Phase 8: make the cache match the server EXACTLY: delete everything,
     * then insert the fresh list, in ONE database transaction. Observers
     * (Flows) see the old list or the new one, never an empty moment.
     * A plain REPLACE upsert would never remove rows deleted on the server.
     */
    @Transaction
    suspend fun replaceAll(accounts: List<AccountEntity>) {
        deleteAll()
        insertAccounts(accounts)
    }
}
