package co.bitfuse.spendwise.domain.repository

import co.bitfuse.spendwise.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun updateCurrency(currencyCode: String)
    suspend fun updateDarkMode(enabled: Boolean)
    suspend fun updateNotifications(enabled: Boolean)
    suspend fun updateMonthlyBudgetStartDay(day: Int)

    /** Phase 8B: download the server's settings (currency, budget start day, ...). */
    suspend fun refreshSettings()
}
