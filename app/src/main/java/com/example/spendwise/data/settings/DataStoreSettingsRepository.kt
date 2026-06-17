package com.example.spendwise.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.spendwise.core.datastore.settingsDataStore
import com.example.spendwise.domain.model.AppSettings
import com.example.spendwise.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> =
        context.settingsDataStore.data.map { preferences ->
            AppSettings(
                currencyCode = preferences[CURRENCY_CODE] ?: "USD",
                darkModeEnabled = preferences[DARK_MODE_ENABLED] ?: false,
                notificationsEnabled = preferences[NOTIFICATIONS_ENABLED] ?: true,
                monthlyBudgetStartDay = preferences[MONTHLY_BUDGET_START_DAY] ?: 1,
                isFirstLaunch = preferences[IS_FIRST_LAUNCH] ?: true,
                demoDataInitialized = preferences[DEMO_DATA_INITIALIZED] ?: false,
            )
        }

    override suspend fun updateCurrency(currencyCode: String) {
        context.settingsDataStore.edit { it[CURRENCY_CODE] = currencyCode }
    }

    override suspend fun updateDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[DARK_MODE_ENABLED] = enabled }
    }

    override suspend fun updateNotifications(enabled: Boolean) {
        context.settingsDataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    override suspend fun updateMonthlyBudgetStartDay(day: Int) {
        context.settingsDataStore.edit { it[MONTHLY_BUDGET_START_DAY] = day.coerceIn(1, 28) }
    }

    override suspend fun markDemoDataInitialized(initialized: Boolean) {
        context.settingsDataStore.edit {
            it[DEMO_DATA_INITIALIZED] = initialized
            it[IS_FIRST_LAUNCH] = false
        }
    }

    private companion object {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MONTHLY_BUDGET_START_DAY = intPreferencesKey("monthly_budget_start_day")
        val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
        val DEMO_DATA_INITIALIZED = booleanPreferencesKey("demo_data_initialized")
    }
}
