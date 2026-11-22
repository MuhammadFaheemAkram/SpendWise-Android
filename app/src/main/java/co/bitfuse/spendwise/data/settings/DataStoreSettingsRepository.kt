package co.bitfuse.spendwise.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import co.bitfuse.spendwise.core.datastore.settingsDataStore
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.domain.model.AppSettings
import co.bitfuse.spendwise.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/**
 * Phase 8B: two kinds of settings, two homes.
 *
 *   SERVER settings (currency, budget start day, notifications, time zone):
 *     the server's behaviour depends on them, and they follow the user to
 *     every device. Changes go to PATCH /settings FIRST; DataStore keeps a
 *     copy so the Settings screen works offline.
 *   DEVICE settings (dark mode): only this phone cares. DataStore only.
 */
@Singleton
class DataStoreSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: SpendWiseApi,
    private val json: Json,
    private val dataChanges: DataChangesRepositoryImpl,
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> =
        context.settingsDataStore.data.map { preferences ->
            AppSettings(
                currencyCode = preferences[CURRENCY_CODE] ?: "USD",
                darkModeEnabled = preferences[DARK_MODE_ENABLED] ?: false,
                notificationsEnabled = preferences[NOTIFICATIONS_ENABLED] ?: true,
                monthlyBudgetStartDay = preferences[MONTHLY_BUDGET_START_DAY] ?: 1,
            )
        }

    override suspend fun updateCurrency(currencyCode: String) =
        updateOnServer(SettingsUpdateDto(currency = currencyCode))

    override suspend fun updateDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[DARK_MODE_ENABLED] = enabled } // device only
    }

    override suspend fun updateNotifications(enabled: Boolean) =
        updateOnServer(SettingsUpdateDto(notificationsEnabled = enabled))

    override suspend fun updateMonthlyBudgetStartDay(day: Int) =
        updateOnServer(SettingsUpdateDto(budgetStartDay = day)) // the server checks 1-28

    /**
     * Download the server's settings into DataStore. Also keeps the server's
     * TIME ZONE in step with the phone's: someone who flies from Karachi to
     * London should get London months and due dates without opening Settings.
     */
    override suspend fun refreshSettings() {
        var settings = apiCall(json) { api.getSettings() }
        val phoneZone = ZoneId.systemDefault().id
        if (settings.timeZone != phoneZone) {
            settings = apiCall(json) { api.updateSettings(SettingsUpdateDto(timeZone = phoneZone)) }
            dataChanges.markChanged() // months moved: dashboards must re-ask
        }
        saveLocally(settings)
    }

    private suspend fun updateOnServer(change: SettingsUpdateDto) {
        val saved = apiCall(json) { api.updateSettings(change) }
        saveLocally(saved)
        // Currency and budget start day change the dashboard, budgets and reports.
        dataChanges.markChanged()
    }

    private suspend fun saveLocally(settings: SettingsDto) {
        context.settingsDataStore.edit { preferences ->
            preferences[CURRENCY_CODE] = settings.currency
            preferences[NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            preferences[MONTHLY_BUDGET_START_DAY] = settings.budgetStartDay
        }
    }

    private companion object {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MONTHLY_BUDGET_START_DAY = intPreferencesKey("monthly_budget_start_day")
    }
}
