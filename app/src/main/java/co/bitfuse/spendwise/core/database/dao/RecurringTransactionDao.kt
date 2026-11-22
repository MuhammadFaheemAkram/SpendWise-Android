package co.bitfuse.spendwise.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import co.bitfuse.spendwise.core.database.entity.RecurringTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTransactionDao {
    @Query("SELECT * FROM recurring_transactions ORDER BY nextRunDate ASC")
    fun observeRecurringTransactions(): Flow<List<RecurringTransactionEntity>>

    @Query("SELECT * FROM recurring_transactions WHERE isEnabled = 1 ORDER BY nextRunDate ASC")
    fun observeEnabledRecurringTransactions(): Flow<List<RecurringTransactionEntity>>

    @Query("SELECT * FROM recurring_transactions WHERE id = :id")
    suspend fun getRecurringTransaction(id: String): RecurringTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringTransaction(recurringTransaction: RecurringTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringTransactions(recurringTransactions: List<RecurringTransactionEntity>)

    @Update
    suspend fun updateRecurringTransaction(recurringTransaction: RecurringTransactionEntity)

    @Query("DELETE FROM recurring_transactions WHERE id = :id")
    suspend fun deleteRecurringTransactionById(id: String)

    @Query("DELETE FROM recurring_transactions")
    suspend fun deleteAll()

    /** Phase 8B: make the cache match the server exactly (see CategoryDao.replaceAll). */
    @Transaction
    suspend fun replaceAll(recurringTransactions: List<RecurringTransactionEntity>) {
        deleteAll()
        insertRecurringTransactions(recurringTransactions)
    }
}
