package co.bitfuse.spendwise.di

import co.bitfuse.spendwise.data.repository.AccountRepositoryImpl
import co.bitfuse.spendwise.data.repository.BudgetRepositoryImpl
import co.bitfuse.spendwise.data.repository.CategoryRepositoryImpl
import co.bitfuse.spendwise.data.repository.DashboardRepositoryImpl
import co.bitfuse.spendwise.data.repository.DemoDataRepositoryImpl
import co.bitfuse.spendwise.data.repository.RecurringTransactionRepositoryImpl
import co.bitfuse.spendwise.data.repository.ReportRepositoryImpl
import co.bitfuse.spendwise.data.repository.TransactionRepositoryImpl
import co.bitfuse.spendwise.data.settings.DataStoreSettingsRepository
import co.bitfuse.spendwise.domain.repository.AccountRepository
import co.bitfuse.spendwise.domain.repository.BudgetRepository
import co.bitfuse.spendwise.domain.repository.CategoryRepository
import co.bitfuse.spendwise.domain.repository.DashboardRepository
import co.bitfuse.spendwise.domain.repository.DemoDataRepository
import co.bitfuse.spendwise.domain.repository.RecurringTransactionRepository
import co.bitfuse.spendwise.domain.repository.ReportRepository
import co.bitfuse.spendwise.domain.repository.SettingsRepository
import co.bitfuse.spendwise.domain.repository.TransactionRepository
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
