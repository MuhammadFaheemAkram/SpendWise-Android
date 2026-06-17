package com.example.spendwise.feature.transactiondetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.ConfirmationDialog
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.SpendWiseButton
import com.example.spendwise.feature.addtransaction.AddTransactionContent
import com.example.spendwise.domain.model.TransactionType
import kotlinx.coroutines.launch

@Composable
fun TransactionDetailScreen(
    transactionId: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TransactionDetailEffect.NavigateBack -> onNavigateBack()
                is TransactionDetailEffect.ShowSnackbar -> {
                    scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        TransactionDetailContent(
            uiState = uiState,
            transactionId = transactionId,
            onEditClick = viewModel::enterEditMode,
            onCancelEdit = viewModel::cancelEditMode,
            onDeleteClick = viewModel::requestDelete,
            onDismissDelete = viewModel::dismissDeleteDialog,
            onConfirmDelete = viewModel::confirmDelete,
            onTitleChange = viewModel::updateTitle,
            onAmountChange = viewModel::updateAmount,
            onTypeSelected = viewModel::selectType,
            onCategorySelected = viewModel::selectCategory,
            onAccountSelected = viewModel::selectAccount,
            onDateSelected = viewModel::selectDate,
            onNoteChange = viewModel::updateNote,
            onSaveEdit = viewModel::updateTransaction,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun TransactionDetailContent(
    uiState: TransactionDetailUiState,
    transactionId: String,
    onEditClick: () -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (String) -> Unit,
    onAccountSelected: (String) -> Unit,
    onDateSelected: (Long) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null -> ErrorState(
            title = "Transaction unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
        )

        uiState.transaction == null -> EmptyState(
            title = "Transaction not found",
            message = "The selected transaction could not be loaded.",
            modifier = modifier,
        )

        uiState.isEditMode -> Column(modifier = modifier.fillMaxSize()) {
            AddTransactionContent(
                uiState = uiState.formState,
                onTitleChange = onTitleChange,
                onAmountChange = onAmountChange,
                onTypeSelected = onTypeSelected,
                onCategorySelected = onCategorySelected,
                onAccountSelected = onAccountSelected,
                onDateSelected = onDateSelected,
                onNoteChange = onNoteChange,
                onSaveClick = onSaveEdit,
                saveButtonText = "Update transaction",
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = onCancelEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
            ) {
                Text(text = "Cancel edit")
            }
        }

        else -> TransactionDetailReadOnlyContent(
            transaction = uiState.transaction,
            transactionId = transactionId,
            isDeleting = uiState.isDeleting,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
            modifier = modifier,
        )
    }

    if (uiState.showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete transaction?",
            message = "This transaction will be removed from local storage.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDelete,
        )
    }
}

@Composable
private fun TransactionDetailReadOnlyContent(
    transaction: TransactionDetailUiModel,
    transactionId: String,
    isDeleting: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = transaction.amount,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "ID: $transactionId",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            DetailCard(transaction = transaction)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SpendWiseButton(
                    text = "Edit",
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                        )
                    },
                )
                OutlinedButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                    )
                    Text(
                        text = "Delete",
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailCard(transaction: TransactionDetailUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DetailRow(label = "Type", value = transaction.type)
            DetailRow(label = "Category", value = transaction.categoryName)
            DetailRow(label = "Account", value = transaction.accountName)
            DetailRow(label = "Date", value = transaction.date)
            DetailRow(label = "Note", value = transaction.note)
            DetailRow(label = "Created", value = transaction.createdAt)
            DetailRow(label = "Updated", value = transaction.updatedAt)
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
