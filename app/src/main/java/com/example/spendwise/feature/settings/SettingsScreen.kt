package com.example.spendwise.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.CategoryChip
import com.example.spendwise.core.designsystem.component.ConfirmationDialog
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.SpendWiseButton

private val currencyOptions = listOf("USD", "EUR", "GBP", "PKR")

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        SettingsContent(
            uiState = uiState,
            onCurrencySelected = viewModel::selectCurrency,
            onDarkModeChanged = viewModel::setDarkMode,
            onNotificationsChanged = viewModel::setNotifications,
            onDecreaseBudgetStartDay = viewModel::decreaseBudgetStartDay,
            onIncreaseBudgetStartDay = viewModel::increaseBudgetStartDay,
            onResetDemoData = viewModel::requestResetDemoData,
            modifier = Modifier.padding(innerPadding),
        )
    }

    if (uiState.showResetConfirmation) {
        ConfirmationDialog(
            title = "Reset demo data",
            message = "This replaces local transactions, budgets, categories, accounts, and recurring transactions with the demo dataset.",
            confirmLabel = "Reset",
            dismissLabel = "Cancel",
            onConfirm = viewModel::confirmResetDemoData,
            onDismiss = viewModel::dismissResetConfirmation,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onCurrencySelected: (String) -> Unit,
    onDarkModeChanged: (Boolean) -> Unit,
    onNotificationsChanged: (Boolean) -> Unit,
    onDecreaseBudgetStartDay: () -> Unit,
    onIncreaseBudgetStartDay: () -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.errorMessage != null) {
        ErrorState(
            title = "Settings unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            PreferenceCard(
                title = "Currency",
                subtitle = "Amounts use ${uiState.currencyCode}",
                icon = Icons.Outlined.Paid,
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencyOptions.forEach { currency ->
                        CategoryChip(
                            label = currency,
                            selected = uiState.currencyCode == currency,
                            onClick = { onCurrencySelected(currency) },
                        )
                    }
                }
            }
        }

        item {
            PreferenceCard(
                title = "Appearance",
                subtitle = if (uiState.darkModeEnabled) "Dark theme is active" else "Light theme is active",
                icon = Icons.Outlined.DarkMode,
            ) {
                ToggleRow(
                    title = "Dark mode",
                    subtitle = "Apply the selected theme across SpendWise",
                    checked = uiState.darkModeEnabled,
                    onCheckedChange = onDarkModeChanged,
                )
            }
        }

        item {
            PreferenceCard(
                title = "Notifications",
                subtitle = if (uiState.notificationsEnabled) "Recurring reminders are on" else "Recurring reminders are off",
                icon = Icons.Outlined.Notifications,
            ) {
                ToggleRow(
                    title = "Recurring transaction reminders",
                    subtitle = "Allow reminder scheduling for enabled recurring items",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = onNotificationsChanged,
                )
            }
        }

        item {
            PreferenceCard(
                title = "Monthly budget",
                subtitle = "Cycle starts on day ${uiState.monthlyBudgetStartDay}",
                icon = Icons.Outlined.Savings,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onDecreaseBudgetStartDay) {
                        Text("-")
                    }
                    Text(
                        text = "Day ${uiState.monthlyBudgetStartDay}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedButton(onClick = onIncreaseBudgetStartDay) {
                        Text("+")
                    }
                }
            }
        }

        item {
            PreferenceCard(
                title = "Demo data",
                subtitle = if (uiState.demoDataInitialized) "Demo seed is initialized" else "Demo seed will initialize on demand",
                icon = Icons.Outlined.DeleteSweep,
            ) {
                SpendWiseButton(
                    text = "Reset demo data",
                    onClick = onResetDemoData,
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = uiState.isResettingDemoData,
                )
            }
        }

        item {
            AboutSettingsCard()
        }
    }
}

@Composable
private fun PreferenceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = DividerDefaults.color.copy(alpha = 0.6f))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun AboutSettingsCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("About SpendWise", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Open-source personal finance tracker built with Compose, Room, Hilt, Coroutines, Flow, DataStore, and WorkManager.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
