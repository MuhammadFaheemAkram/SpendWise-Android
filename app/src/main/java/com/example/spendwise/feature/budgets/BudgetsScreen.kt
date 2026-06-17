package com.example.spendwise.feature.budgets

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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.BudgetProgressCard
import com.example.spendwise.core.designsystem.component.CategoryChip
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.MonthSelector
import com.example.spendwise.core.designsystem.component.SpendWiseAmountField
import com.example.spendwise.core.designsystem.component.SpendWiseButton
import com.example.spendwise.feature.dashboard.toReadableMonth

@Composable
fun BudgetsScreen(
    modifier: Modifier = Modifier,
    viewModel: BudgetsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BudgetsEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BudgetsContent(
            uiState = uiState,
            onPreviousMonth = viewModel::selectPreviousMonth,
            onNextMonth = viewModel::selectNextMonth,
            onAddBudget = viewModel::startCreateBudget,
            onEditBudget = viewModel::startEditBudget,
            onDeleteBudget = viewModel::deleteBudget,
            onDismissForm = viewModel::dismissBudgetForm,
            onCategorySelected = viewModel::selectCategory,
            onLimitChanged = viewModel::updateLimit,
            onSaveBudget = viewModel::saveBudget,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun BudgetsContent(
    uiState: BudgetsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetProgressUiModel) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onDismissForm: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onLimitChanged: (String) -> Unit,
    onSaveBudget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null -> ErrorState(
            title = "Budgets unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                MonthSelector(
                    monthLabel = uiState.selectedMonth.toReadableMonth(),
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                )
            }
            item {
                SpendWiseButton(
                    text = "Add budget",
                    onClick = onAddBudget,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                        )
                    },
                )
            }
            if (uiState.budgets.isEmpty()) {
                item {
                    EmptyState(
                        title = "No budgets yet",
                        message = "Create a budget for a spending category.",
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            } else {
                items(uiState.budgets, key = { it.id }) { budget ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BudgetProgressCard(
                            categoryName = budget.categoryName,
                            spent = budget.spent,
                            limit = budget.limit,
                            progress = budget.progress,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onEditBudget(budget) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = "Edit")
                            }
                            OutlinedButton(
                                onClick = { onDeleteBudget(budget.id) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.formState.isVisible) {
        BudgetFormDialog(
            formState = uiState.formState,
            categories = uiState.expenseCategories,
            onDismiss = onDismissForm,
            onCategorySelected = onCategorySelected,
            onLimitChanged = onLimitChanged,
            onSave = onSaveBudget,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetFormDialog(
    formState: BudgetFormUiState,
    categories: List<BudgetCategoryOptionUiModel>,
    onDismiss: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onLimitChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (formState.isEditing) "Edit budget" else "New budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { category ->
                        CategoryChip(
                            label = category.name,
                            selected = formState.selectedCategoryId == category.id,
                            onClick = { onCategorySelected(category.id) },
                        )
                    }
                }
                formState.categoryError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
                SpendWiseAmountField(
                    value = formState.limit,
                    onValueChange = onLimitChanged,
                    label = "Monthly limit",
                    errorMessage = formState.limitError,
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
