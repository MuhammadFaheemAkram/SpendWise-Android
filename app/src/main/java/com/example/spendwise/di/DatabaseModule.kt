package com.example.spendwise.di

import android.content.Context
import androidx.room.Room
import com.example.spendwise.core.database.SpendWiseDatabase
import com.example.spendwise.core.database.dao.AccountDao
import com.example.spendwise.core.database.dao.BudgetDao
import com.example.spendwise.core.database.dao.CategoryDao
import com.example.spendwise.core.database.dao.RecurringTransactionDao
import com.example.spendwise.core.database.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideSpendWiseDatabase(
        @ApplicationContext context: Context,
    ): SpendWiseDatabase = Room.databaseBuilder(
        context = context,
        klass = SpendWiseDatabase::class.java,
        name = "spendwise.db",
    ).build()

    @Provides
    fun provideTransactionDao(database: SpendWiseDatabase): TransactionDao =
        database.transactionDao()

    @Provides
    fun provideCategoryDao(database: SpendWiseDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    fun provideAccountDao(database: SpendWiseDatabase): AccountDao =
        database.accountDao()

    @Provides
    fun provideBudgetDao(database: SpendWiseDatabase): BudgetDao =
        database.budgetDao()

    @Provides
    fun provideRecurringTransactionDao(database: SpendWiseDatabase): RecurringTransactionDao =
        database.recurringTransactionDao()
}
