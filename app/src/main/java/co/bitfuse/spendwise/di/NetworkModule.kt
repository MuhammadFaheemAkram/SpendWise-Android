package co.bitfuse.spendwise.di

import co.bitfuse.spendwise.core.network.FakeFinanceApiService
import co.bitfuse.spendwise.core.network.FinanceApiService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {
    @Binds
    @Singleton
    abstract fun bindFinanceApiService(
        fakeFinanceApiService: FakeFinanceApiService,
    ): FinanceApiService
}
