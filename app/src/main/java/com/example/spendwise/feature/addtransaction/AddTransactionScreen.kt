package com.example.spendwise.feature.addtransaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.CategoryChip
import com.example.spendwise.core.designsystem.component.SpendWiseAmountField
import com.example.spendwise.core.designsystem.component.SpendWiseButton
import com.example.spendwise.core.designsystem.component.SpendWiseTextField
import com.example.spendwise.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun AddTransactionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddTransactionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AddTransactionEffect.NavigateBack -> onNavigateBack()
                is AddTransactionEffect.ShowSnackbar -> {
                    scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        AddTransactionContent(
            uiState = uiState,
            onTitleChange = viewModel::updateTitle,
            onAmountChange = viewModel::updateAmount,
            onTypeSelected = viewModel::selectType,
            onCategorySelected = viewModel::selectCategory,
            onAccountSelected = viewModel::selectAccount,
            onDateSelected = viewModel::selectDate,
            onNoteChange = viewModel::updateNote,
            onSaveClick = viewModel::saveTransaction,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun AddTransactionContent(
    uiState: AddTransactionUiState,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (String) -> Unit,
    onAccountSelected: (String) -> Unit,
    onDateSelected: (Long) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    saveButtonText: String = "Save transaction",
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("transaction_form"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Text(
                text = "Transaction details",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            TransactionTypeSelector(
                selectedType = uiState.selectedType,
                onTypeSelected = onTypeSelected,
            )
        }
        item {
            SpendWiseTextField(
                value = uiState.title,
                onValueChange = onTitleChange,
                label = "Title",
                placeholder = "Coffee, salary, rent",
                errorMessage = uiState.titleError,
                modifier = Modifier.testTag("title_field"),
            )
        }
        item {
            SpendWiseAmountField(
                value = uiState.amount,
                onValueChange = onAmountChange,
                errorMessage = uiState.amountError,
                modifier = Modifier.testTag("amount_field"),
            )
        }
        item {
            TransactionOptionSection(
                title = "Category",
                options = uiState.selectedCategories,
                selectedId = uiState.selectedCategoryId,
                onOptionSelected = onCategorySelected,
                emptyText = "No categories available for this type.",
                errorMessage = uiState.categoryError,
            )
        }
        item {
            TransactionOptionSection(
                title = "Account",
                options = uiState.accounts,
                selectedId = uiState.selectedAccountId,
                onOptionSelected = onAccountSelected,
                emptyText = "No accounts available.",
                errorMessage = uiState.accountError,
            )
        }
        item {
            TransactionDateField(
                selectedDate = uiState.selectedDate,
                onDateSelected = onDateSelected,
            )
        }
        item {
            SpendWiseTextField(
                value = uiState.note,
                onValueChange = onNoteChange,
                label = "Notes",
                placeholder = "Optional note",
                singleLine = false,
            )
        }
        item {
            SpendWiseButton(
                text = saveButtonText,
                onClick = onSaveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_transaction_button"),
                isLoading = uiState.isSaving,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Type",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TransactionType.entries.forEach { type ->
                CategoryChip(
                    label = type.name.lowercase().replaceFirstChar { it.titlecase() },
                    selected = selectedType == type,
                    onClick = { onTypeSelected(type) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionOptionSection(
    title: String,
    options: List<TransactionFormOptionUiModel>,
    selectedId: String?,
    onOptionSelected: (String) -> Unit,
    emptyText: String,
    errorMessage: String?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (options.isEmpty()) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                options.forEach { option ->
                    CategoryChip(
                        label = option.label,
                        selected = selectedId == option.id,
                        onClick = { onOptionSelected(option.id) },
                    )
                }
            }
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDateField(
    selectedDate: Long,
    onDateSelected: (Long) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Date",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = selectedDate.toDateLabel())
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDateSelected(datePickerState.selectedDateMillis ?: selectedDate)
                        showDatePicker = false
                    },
                ) {
                    Text(text = "Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun Long.toDateLabel(): String =
    SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(this))
