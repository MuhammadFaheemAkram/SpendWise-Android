package com.example.spendwise.domain.usecase.settings

import com.example.spendwise.domain.model.AppSettings
import com.example.spendwise.domain.repository.DemoDataRepository
import com.example.spendwise.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsUseCasesTest {
    @Test
    fun updateCurrency_persistsSelectedCurrency() = runTest {
        val repository = FakeSettingsRepository()
        val useCase = UpdateCurrencyUseCase(repository)

        useCase("PKR")

        assertEquals("PKR", repository.observeSettings().first().currencyCode)
    }

    @Test
    fun updateTheme_persistsDarkModePreference() = runTest {
        val repository = FakeSettingsRepository()
        val useCase = UpdateThemeUseCase(repository)

        useCase(true)

        assertTrue(repository.observeSettings().first().darkModeEnabled)
    }

    @Test
    fun updateNotificationSetting_persistsNotificationPreference() = runTest {
        val repository = FakeSettingsRepository()
        val useCase = UpdateNotificationSettingUseCase(repository)

        useCase(false)

        assertFalse(repository.observeSettings().first().notificationsEnabled)
    }

    @Test
    fun updateMonthlyBudgetStartDay_clampsThroughRepositoryContract() = runTest {
        val repository = FakeSettingsRepository()
        val useCase = UpdateMonthlyBudgetStartDayUseCase(repository)

        useCase(35)

        assertEquals(28, repository.observeSettings().first().monthlyBudgetStartDay)
    }

    @Test
    fun resetDemoData_resetsLocalDataAndMarksSeedInitialized() = runTest {
        val settingsRepository = FakeSettingsRepository()
        val demoDataRepository = FakeDemoDataRepository()
        val useCase = ResetDemoDataUseCase(demoDataRepository, settingsRepository)

        useCase()

        assertTrue(demoDataRepository.resetCalled)
        assertTrue(settingsRepository.observeSettings().first().demoDataInitialized)
        assertFalse(settingsRepository.observeSettings().first().isFirstLaunch)
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val settings = MutableStateFlow(AppSettings())

        override fun observeSettings(): Flow<AppSettings> = settings

        override suspend fun updateCurrency(currencyCode: String) {
            settings.value = settings.value.copy(currencyCode = currencyCode)
        }

        override suspend fun updateDarkMode(enabled: Boolean) {
            settings.value = settings.value.copy(darkModeEnabled = enabled)
        }

        override suspend fun updateNotifications(enabled: Boolean) {
            settings.value = settings.value.copy(notificationsEnabled = enabled)
        }

        override suspend fun updateMonthlyBudgetStartDay(day: Int) {
            settings.value = settings.value.copy(monthlyBudgetStartDay = day.coerceIn(1, 28))
        }

        override suspend fun markDemoDataInitialized(initialized: Boolean) {
            settings.value = settings.value.copy(
                demoDataInitialized = initialized,
                isFirstLaunch = false,
            )
        }
    }

    private class FakeDemoDataRepository : DemoDataRepository {
        var resetCalled = false

        override suspend fun resetDemoData() {
            resetCalled = true
        }
    }
}
