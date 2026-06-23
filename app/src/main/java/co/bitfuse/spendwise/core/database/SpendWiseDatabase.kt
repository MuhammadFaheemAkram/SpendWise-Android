package co.bitfuse.spendwise.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import co.bitfuse.spendwise.core.database.dao.AccountDao
import co.bitfuse.spendwise.core.database.dao.BudgetDao
import co.bitfuse.spendwise.core.database.dao.CategoryDao
import co.bitfuse.spendwise.core.database.dao.RecurringTransactionDao
import co.bitfuse.spendwise.core.database.dao.TransactionDao
import co.bitfuse.spendwise.core.database.entity.AccountEntity
import co.bitfuse.spendwise.core.database.entity.BudgetEntity
import co.bitfuse.spendwise.core.database.entity.CategoryEntity
import co.bitfuse.spendwise.core.database.entity.RecurringTransactionEntity
import co.bitfuse.spendwise.core.database.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        AccountEntity::class,
        BudgetEntity::class,
        RecurringTransactionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SpendWiseDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun accountDao(): AccountDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
}
