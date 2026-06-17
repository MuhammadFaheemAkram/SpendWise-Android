package com.example.spendwise.feature.recurring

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.spendwise.domain.model.RecurrenceFrequency
import com.example.spendwise.domain.model.TransactionType

@Composable
fun RecurringScreen(
    modifier: Modifier = Modifier,
    viewModel: RecurringViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is RecurringEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        RecurringContent(
            uiState = uiState,
            onAdd = viewModel::startCreateRecurring,
            onEdit = viewModel::startEditRecurring,
            onToggleEnabled = viewModel::toggleEnabled,
            onDelete = viewModel::deleteRecurring,
            onDismissForm = viewModel::dismissForm,
            onTitleChanged = viewModel::updateTitle,
            onAmountChanged = viewModel::updateAmount,
            onTypeSelected = viewModel::selectType,
            onCategorySelected = viewModel::selectCategory,
            onAccountSelected = viewModel::selectAccount,
            onFrequencySelected = viewModel::selectFrequency,
            onEnabledChanged = viewModel::setEnabled,
            onSave = viewModel::saveRecurring,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun RecurringContent(
    uiState: RecurringUiState,
    onAdd: () -> Unit,
    onEdit: (RecurringItemUiModel) -> Unit,
    onToggleEnabled: (RecurringItemUiModel) -> Unit,
    onDelete: (String) -> Unit,
    onDismissForm: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (String) -> Unit,
    onAccountSelected: (String) -> Unit,
    onFrequencySelected: (RecurrenceFrequency) -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier)
        uiState.errorMessage != null -> ErrorState("Recurring unavailable", uiState.errorMessage, modifier)
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SpendWiseButton(
                    text = "Add recurring",
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { androidx.compose.material3.Icon(Icons.Outlined.Add, contentDescription = null) },
                )
            }
            if (uiState.recurringTransactions.isEmpty()) {
                item {
                    EmptyState("No recurring transactions", "Create recurring income or expenses.", Modifier.fillParentMaxSize())
                }
            } else {
                items(uiState.recurringTransactions, key = { it.id }) { item ->
                    RecurringCard(item, onEdit, onToggleEnabled, onDelete)
                }
            }
        }
    }

    if (uiState.formState.isVisible) {
        RecurringFormDialog(
            uiState = uiState,
            onDismiss = onDismissForm,
            onTitleChanged = onTitleChanged,
            onAmountChanged = onAmountChanged,
            onTypeSelected = onTypeSelected,
            onCategorySelected = onCategorySelected,
            onAccountSelected = onAccountSelected,
            onFrequencySelected = onFrequencySelected,
            onEnabledChanged = onEnabledChanged,
            onSave = onSave,
        )
    }
}

@Composable
private fun RecurringCard(
    item: RecurringItemUiModel,
    onEdit: (RecurringItemUiModel) -> Unit,
    onToggleEnabled: (RecurringItemUiModel) -> Unit,
    onDelete: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(Icons.Outlined.EventRepeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${item.categoryName} • ${item.accountName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(item.amount, fontWeight = FontWeight.SemiBold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("${item.frequency.name.lowercase().replaceFirstChar { it.titlecase() }} • Next ${item.nextRunDate}")
                    Text(if (item.isEnabled) "Enabled" else "Disabled", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = item.isEnabled,
                    onCheckedChange = { onToggleEnabled(item) },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onEdit(item) }, modifier = Modifier.weight(1f)) { Text("Edit") }
                OutlinedButton(onClick = { onDelete(item.id) }, modifier = Modifier.weight(1f)) { Text("Delete") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecurringFormDialog(
    uiState: RecurringUiState,
    onDismiss: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (String) -> Unit,
    onAccountSelected: (String) -> Unit,
    onFrequencySelected: (RecurrenceFrequency) -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onSave: () -> Unit,
) {
    val form = uiState.formState
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (form.isEditing) "Edit recurring" else "New recurring") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SpendWiseTextField(form.title, onTitleChanged, "Title", errorMessage = form.titleError)
                SpendWiseAmountField(form.amount, onAmountChanged, errorMessage = form.amountError)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TransactionType.entries.forEach { type ->
                        CategoryChip(
                            label = type.name.lowercase().replaceFirstChar { it.titlecase() },
                            selected = form.type == type,
                            onClick = { onTypeSelected(type) },
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.categoryOptions.filter { it.type == form.type }.forEach {
                        CategoryChip(
                            label = it.label,
                            selected = form.categoryId == it.id,
                            onClick = { onCategorySelected(it.id) },
                        )
                    }
                }
                form.categoryError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.accountOptions.forEach {
                        CategoryChip(
                            label = it.label,
                            selected = form.accountId == it.id,
                            onClick = { onAccountSelected(it.id) },
                        )
                    }
                }
                form.accountError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecurrenceFrequency.entries.forEach {
                        CategoryChip(
                            label = it.name.lowercase().replaceFirstChar { word -> word.titlecase() },
                            selected = form.frequency == it,
                            onClick = { onFrequencySelected(it) },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Enabled")
                    Switch(checked = form.isEnabled, onCheckedChange = onEnabledChanged)
                }
            }
        },
        confirmButton = { SpendWiseButton(if (form.isEditing) "Update" else "Create", onSave, isLoading = form.isSaving) },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
