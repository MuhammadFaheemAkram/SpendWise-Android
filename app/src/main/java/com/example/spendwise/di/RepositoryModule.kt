package com.example.spendwise.di

import com.example.spendwise.data.repository.AccountRepositoryImpl
import com.example.spendwise.data.repository.BudgetRepositoryImpl
import com.example.spendwise.data.repository.CategoryRepositoryImpl
import com.example.spendwise.data.repository.DashboardRepositoryImpl
import com.example.spendwise.data.repository.DemoDataRepositoryImpl
import com.example.spendwise.data.repository.RecurringTransactionRepositoryImpl
import com.example.spendwise.data.repository.ReportRepositoryImpl
import com.example.spendwise.data.repository.TransactionRepositoryImpl
import com.example.spendwise.data.settings.DataStoreSettingsRepository
import com.example.spendwise.domain.repository.AccountRepository
import com.example.spendwise.domain.repository.BudgetRepository
import com.example.spendwise.domain.repository.CategoryRepository
import com.example.spendwise.domain.repository.DashboardRepository
import com.example.spendwise.domain.repository.DemoDataRepository
import com.example.spendwise.domain.repository.RecurringTransactionRepository
import com.example.spendwise.domain.repository.ReportRepository
import com.example.spendwise.domain.repository.SettingsRepository
import com.example.spendwise.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindTransactionRepository(
        implementation: TransactionRepositoryImpl,
    ): TransactionRepository

    @Binds
    abstract fun bindCategoryRepository(
        implementation: CategoryRepositoryImpl,
    ): CategoryRepository

    @Binds
    abstract fun bindAccountRepository(
        implementation: AccountRepositoryImpl,
    ): AccountRepository

    @Binds
    abstract fun bindBudgetRepository(
        implementation: BudgetRepositoryImpl,
    ): BudgetRepository

    @Binds
    abstract fun bindDashboardRepository(
        implementation: DashboardRepositoryImpl,
    ): DashboardRepository

    @Binds
    abstract fun bindReportRepository(
        implementation: ReportRepositoryImpl,
    ): ReportRepository

    @Binds
    abstract fun bindRecurringTransactionRepository(
        implementation: RecurringTransactionRepositoryImpl,
    ): RecurringTransactionRepository

    @Binds
    abstract fun bindDemoDataRepository(
        implementation: DemoDataRepositoryImpl,
    ): DemoDataRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        implementation: DataStoreSettingsRepository,
    ): SettingsRepository
}
