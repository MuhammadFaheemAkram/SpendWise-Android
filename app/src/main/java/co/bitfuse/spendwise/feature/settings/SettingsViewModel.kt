package co.bitfuse.spendwise.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.domain.usecase.auth.LogoutUseCase
import co.bitfuse.spendwise.domain.usecase.settings.ObserveSettingsUseCase
import co.bitfuse.spendwise.domain.usecase.settings.UpdateCurrencyUseCase
import co.bitfuse.spendwise.domain.usecase.settings.UpdateMonthlyBudgetStartDayUseCase
import co.bitfuse.spendwise.domain.usecase.settings.UpdateNotificationSettingUseCase
import co.bitfuse.spendwise.domain.usecase.settings.UpdateThemeUseCase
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
import co.bitfuse.spendwise.domain.usecase.settings.RefreshSettingsUseCase

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateCurrencyUseCase: UpdateCurrencyUseCase,
    private val updateThemeUseCase: UpdateThemeUseCase,
    private val updateNotificationSettingUseCase: UpdateNotificationSettingUseCase,
    private val updateMonthlyBudgetStartDayUseCase: UpdateMonthlyBudgetStartDayUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val refreshSettingsUseCase: RefreshSettingsUseCase,
) : ViewModel() {
    private val isLoggingOut = MutableStateFlow(false)
    private val showLogoutConfirmation = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<SettingsEffect>(Channel.BUFFERED)

    val uiState = combine(
        observeSettingsUseCase(),
        isLoggingOut,
        showLogoutConfirmation,
        errorMessage,
    ) { settings, loggingOut, showLogout, error ->
        SettingsUiState(
            currencyCode = settings.currencyCode,
            darkModeEnabled = settings.darkModeEnabled,
            notificationsEnabled = settings.notificationsEnabled,
            monthlyBudgetStartDay = settings.monthlyBudgetStartDay,
            isLoggingOut = loggingOut,
            showLogoutConfirmation = showLogout,
            errorMessage = error,
        )
    }
        .catch { throwable ->
            emit(SettingsUiState(errorMessage = throwable.message ?: "Unable to load settings."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    val effects = effectChannel.receiveAsFlow()

    init {
        // Phase 8B: currency, budget start day and notifications live on the
        // server; download them (DataStore shows the last copy meanwhile).
        viewModelScope.launch { runCatching { refreshSettingsUseCase() } }
    }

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

    // Phase 8A: "Reset demo data" is gone (the demo data lives on the server
    // now: log in as demo@spendwise.app). Its place is taken by Log out.

    fun requestLogout() {
        showLogoutConfirmation.update { true }
    }

    fun dismissLogoutConfirmation() {
        showLogoutConfirmation.update { false }
    }

    fun confirmLogout() {
        viewModelScope.launch {
            isLoggingOut.update { true }
            // logout() never fails: offline, it still logs out on this phone.
            // When it finishes, the session gate replaces the app with the login screen.
            logoutUseCase()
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
                    // Phase 8B: saving now goes to the server and can fail (offline).
                    // Only a snackbar: errorMessage would replace the WHOLE screen
                    // with an error state, and the old values are still valid.
                    val message = throwable.message ?: "Unable to update settings"
                    effectChannel.send(SettingsEffect.ShowSnackbar(message))
                }
        }
    }
}
