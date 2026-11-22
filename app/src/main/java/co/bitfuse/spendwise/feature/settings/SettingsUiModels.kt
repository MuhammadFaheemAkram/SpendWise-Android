package co.bitfuse.spendwise.feature.settings

data class SettingsUiState(
    val currencyCode: String = "USD",
    val darkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val monthlyBudgetStartDay: Int = 1,
    val isLoggingOut: Boolean = false,
    val showLogoutConfirmation: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface SettingsEffect {
    data class ShowSnackbar(val message: String) : SettingsEffect
}
