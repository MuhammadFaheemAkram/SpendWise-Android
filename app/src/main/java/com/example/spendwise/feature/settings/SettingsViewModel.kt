package com.example.spendwise.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.domain.usecase.settings.ObserveSettingsUseCase
import com.example.spendwise.domain.usecase.settings.ResetDemoDataUseCase
import com.example.spendwise.domain.usecase.settings.UpdateCurrencyUseCase
import com.example.spendwise.domain.usecase.settings.UpdateMonthlyBudgetStartDayUseCase
import com.example.spendwise.domain.usecase.settings.UpdateNotificationSettingUseCase
import com.example.spendwise.domain.usecase.settings.UpdateThemeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateCurrencyUseCase: UpdateCurrencyUseCase,
    private val updateThemeUseCase: UpdateThemeUseCase,
    private val updateNotificationSettingUseCase: UpdateNotificationSettingUseCase,
    private val updateMonthlyBudgetStartDayUseCase: UpdateMonthlyBudgetStartDayUseCase,
    private val resetDemoDataUseCase: ResetDemoDataUseCase,
) : ViewModel() {
    private val isResettingDemoData = MutableStateFlow(false)
    private val showResetConfirmation = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<SettingsEffect>(Channel.BUFFERED)

    val uiState = combine(
        observeSettingsUseCase(),
        isResettingDemoData,
        showResetConfirmation,
        errorMessage,
    ) { settings, isResetting, showReset, error ->
        SettingsUiState(
            currencyCode = settings.currencyCode,
            darkModeEnabled = settings.darkModeEnabled,
            notificationsEnabled = settings.notificationsEnabled,
            monthlyBudgetStartDay = settings.monthlyBudgetStartDay,
            demoDataInitialized = settings.demoDataInitialized,
            isResettingDemoData = isResetting,
            showResetConfirmation = showReset,
            errorMessage = error,
        )
    }
        .catch { throwable ->
            emit(SettingsUiState(errorMessage = throwable.message ?: "Unable to load settings."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    val effects = effectChannel.receiveAsFlow()

    fun selectCurrency(currencyCode: String) {
        launchPreferenceUpdate("Currency updated") {
            updateCurrencyUseCase(currencyCode)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        launchPreferenceUpdate(if (enabled) "Dark mode enabled" else "Dark mode disabled") {
            updateThemeUseCase(enabled)
        }
    }

    fun setNotifications(enabled: Boolean) {
        launchPreferenceUpdate(if (enabled) "Notifications enabled" else "Notifications disabled") {
            updateNotificationSettingUseCase(enabled)
        }
    }

    fun increaseBudgetStartDay() {
        val nextDay = (uiState.value.monthlyBudgetStartDay + 1).coerceAtMost(28)
        updateBudgetStartDay(nextDay)
    }

    fun decreaseBudgetStartDay() {
        val nextDay = (uiState.value.monthlyBudgetStartDay - 1).coerceAtLeast(1)
        updateBudgetStartDay(nextDay)
    }

    fun requestResetDemoData() {
        showResetConfirmation.update { true }
    }

    fun dismissResetConfirmation() {
        showResetConfirmation.update { false }
    }

    fun confirmResetDemoData() {
        viewModelScope.launch {
            isResettingDemoData.update { true }
            runCatching {
                resetDemoDataUseCase()
            }.onSuccess {
                showResetConfirmation.update { false }
                effectChannel.send(SettingsEffect.ShowSnackbar("Demo data reset"))
            }.onFailure { throwable ->
                effectChannel.send(SettingsEffect.ShowSnackbar(throwable.message ?: "Unable to reset demo data"))
            }
            isResettingDemoData.update { false }
        }
    }

    private fun updateBudgetStartDay(day: Int) {
        launchPreferenceUpdate("Budget start day updated") {
            updateMonthlyBudgetStartDayUseCase(day)
        }
    }

    private fun launchPreferenceUpdate(
        successMessage: String,
        block: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            runCatching { block() }
                .onSuccess {
                    errorMessage.update { null }
                    effectChannel.send(SettingsEffect.ShowSnackbar(successMessage))
                }
                .onFailure { throwable ->
                    val message = throwable.message ?: "Unable to update settings"
                    errorMessage.update { message }
                    effectChannel.send(SettingsEffect.ShowSnackbar(message))
                }
        }
    }
}
