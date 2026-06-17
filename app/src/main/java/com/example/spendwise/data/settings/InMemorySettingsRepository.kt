package com.example.spendwise.data.settings

import com.example.spendwise.domain.model.AppSettings
import com.example.spendwise.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class InMemorySettingsRepository @Inject constructor() : SettingsRepository {
    private val settings = MutableStateFlow(AppSettings())

    override fun observeSettings(): Flow<AppSettings> = settings

    override suspend fun updateCurrency(currencyCode: String) {
        settings.update { it.copy(currencyCode = currencyCode) }
    }

    override suspend fun updateDarkMode(enabled: Boolean) {
        settings.update { it.copy(darkModeEnabled = enabled) }
    }

    override suspend fun updateNotifications(enabled: Boolean) {
        settings.update { it.copy(notificationsEnabled = enabled) }
    }

    override suspend fun updateMonthlyBudgetStartDay(day: Int) {
        settings.update { it.copy(monthlyBudgetStartDay = day.coerceIn(1, 28)) }
    }

    override suspend fun markDemoDataInitialized(initialized: Boolean) {
        settings.update { it.copy(demoDataInitialized = initialized, isFirstLaunch = false) }
    }
}
