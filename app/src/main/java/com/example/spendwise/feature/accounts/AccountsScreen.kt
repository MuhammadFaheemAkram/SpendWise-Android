package com.example.spendwise.feature.accounts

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.CategoryChip
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.SpendWiseAmountField
import com.example.spendwise.core.designsystem.component.SpendWiseButton
import com.example.spendwise.core.designsystem.component.SpendWiseTextField
import com.example.spendwise.core.designsystem.component.SummaryCard
import com.example.spendwise.domain.model.AccountType

@Composable
fun AccountsScreen(
    modifier: Modifier = Modifier,
    viewModel: AccountsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is AccountsEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        AccountsContent(
            uiState = uiState,
            onAddAccount = viewModel::startCreateAccount,
            onEditAccount = viewModel::startEditAccount,
            onDeleteAccount = viewModel::deleteAccount,
            onDismissForm = viewModel::dismissForm,
            onNameChanged = viewModel::updateName,
            onTypeSelected = viewModel::selectType,
            onStartingBalanceChanged = viewModel::updateStartingBalance,
            onSaveAccount = viewModel::saveAccount,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun AccountsContent(
    uiState: AccountsUiState,
    onAddAccount: () -> Unit,
    onEditAccount: (AccountUiModel) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onDismissForm: () -> Unit,
    onNameChanged: (String) -> Unit,
    onTypeSelected: (AccountType) -> Unit,
    onStartingBalanceChanged: (String) -> Unit,
    onSaveAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null -> ErrorState(
            title = "Accounts unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SummaryCard(
                    title = "Total calculated balance",
                    value = uiState.totalBalance,
                    subtitle = "Starting balances plus transaction activity",
                    icon = Icons.Outlined.AccountBalanceWallet,
                )
            }
            item {
                SpendWiseButton(
                    text = "Add account",
                    onClick = onAddAccount,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                        )
                    },
                )
            }
            if (uiState.accounts.isEmpty()) {
                item {
                    EmptyState(
                        title = "No accounts",
                        message = "Create accounts to track where money moves.",
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            } else {
                items(uiState.accounts, key = { it.id }) { account ->
                    AccountCard(
                        account = account,
                        onEditAccount = onEditAccount,
                        onDeleteAccount = onDeleteAccount,
                    )
                }
            }
        }
    }

    if (uiState.formState.isVisible) {
        AccountFormDialog(
            formState = uiState.formState,
            onDismiss = onDismissForm,
            onNameChanged = onNameChanged,
            onTypeSelected = onTypeSelected,
            onStartingBalanceChanged = onStartingBalanceChanged,
            onSave = onSaveAccount,
        )
    }
}

@Composable
private fun AccountCard(
    account: AccountUiModel,
    onEditAccount: (AccountUiModel) -> Unit,
    onDeleteAccount: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.material3.Icon(
                    imageVector = account.type.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = account.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = account.type.name.lowercase().replaceFirstChar { it.titlecase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = account.calculatedBalance,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = "Income ${account.income} • Expenses ${account.expenses}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onEditAccount(account) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "Edit")
                }
                OutlinedButton(
                    onClick = { onDeleteAccount(account.id) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "Delete")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountFormDialog(
    formState: AccountFormUiState,
    onDismiss: () -> Unit,
    onNameChanged: (String) -> Unit,
    onTypeSelected: (AccountType) -> Unit,
    onStartingBalanceChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (formState.isEditing) "Edit account" else "New account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SpendWiseTextField(
                    value = formState.name,
                    onValueChange = onNameChanged,
                    label = "Name",
                    errorMessage = formState.nameError,
                )
                Text("Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccountType.entries.forEach { type ->
                        CategoryChip(
                            label = type.name.lowercase().replaceFirstChar { it.titlecase() },
                            selected = formState.type == type,
                            onClick = { onTypeSelected(type) },
                        )
                    }
                }
                SpendWiseAmountField(
                    value = formState.startingBalance,
                    onValueChange = onStartingBalanceChanged,
                    label = "Starting balance",
                    errorMessage = formState.balanceError,
                )
            }
        },
        confirmButton = {
            SpendWiseButton(
                text = if (formState.isEditing) "Update" else "Create",
                onClick = onSave,
                isLoading = formState.isSaving,
            )
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        },
    )
}

private val AccountType.icon: ImageVector
    get() = when (this) {
        AccountType.CASH -> Icons.Outlined.Payments
        AccountType.BANK -> Icons.Outlined.AccountBalanceWallet
        AccountType.WALLET -> Icons.Outlined.Wallet
    }
