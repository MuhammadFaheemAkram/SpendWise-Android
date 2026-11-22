package co.bitfuse.spendwise.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import co.bitfuse.spendwise.core.database.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY type ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type ORDER BY name ASC")
    fun observeCategoriesByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: String)

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :id")
    suspend fun getTransactionUsageCount(id: String): Int

    @Query("SELECT COUNT(*) FROM budgets WHERE categoryId = :id")
    suspend fun getBudgetUsageCount(id: String): Int

    @Query("SELECT COUNT(*) FROM recurring_transactions WHERE categoryId = :id")
    suspend fun getRecurringUsageCount(id: String): Int

    @Query("DELETE FROM categories")
    suspend fun deleteAll()

    /**
     * Phase 8: make the cache match the server EXACTLY: delete everything,
     * then insert the fresh list, in ONE database transaction. Observers
     * (Flows) see the old list or the new one, never an empty moment.
     * A plain REPLACE upsert would never remove rows deleted on the server.
     */
    @Transaction
    suspend fun replaceAll(categories: List<CategoryEntity>) {
        deleteAll()
        insertCategories(categories)
    }
}
