package com.example.spendwise.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.spendwise.core.database.dao.AccountDao
import com.example.spendwise.core.database.dao.BudgetDao
import com.example.spendwise.core.database.dao.CategoryDao
import com.example.spendwise.core.database.dao.RecurringTransactionDao
import com.example.spendwise.core.database.dao.TransactionDao
import com.example.spendwise.core.database.entity.AccountEntity
import com.example.spendwise.core.database.entity.BudgetEntity
import com.example.spendwise.core.database.entity.CategoryEntity
import com.example.spendwise.core.database.entity.RecurringTransactionEntity
import com.example.spendwise.core.database.entity.TransactionEntity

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
