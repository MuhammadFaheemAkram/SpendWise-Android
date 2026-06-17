package com.example.spendwise.domain.repository

import com.example.spendwise.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun updateCurrency(currencyCode: String)
    suspend fun updateDarkMode(enabled: Boolean)
    suspend fun updateNotifications(enabled: Boolean)
    suspend fun updateMonthlyBudgetStartDay(day: Int)
    suspend fun markDemoDataInitialized(initialized: Boolean)
}
