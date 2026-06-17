package com.example.spendwise.feature.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendwise.core.designsystem.component.CategoryChip
import com.example.spendwise.core.designsystem.component.EmptyState
import com.example.spendwise.core.designsystem.component.ErrorState
import com.example.spendwise.core.designsystem.component.LoadingState
import com.example.spendwise.core.designsystem.component.SpendWiseButton
import com.example.spendwise.core.designsystem.component.SpendWiseTextField
import com.example.spendwise.domain.model.TransactionType

private val categoryColors = listOf("#2F855A", "#2B6CB0", "#B7791F", "#C53030", "#805AD5", "#319795")
private val categoryIcons = listOf("restaurant", "directions_car", "shopping_bag", "receipt", "work", "favorite")

@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CategoriesEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        CategoriesContent(
            uiState = uiState,
            onAddCategory = viewModel::startCreateCategory,
            onEditCategory = viewModel::startEditCategory,
            onDeleteCategory = viewModel::deleteCategory,
            onDismissForm = viewModel::dismissForm,
            onNameChanged = viewModel::updateName,
            onTypeSelected = viewModel::selectType,
            onIconSelected = viewModel::selectIcon,
            onColorSelected = viewModel::selectColor,
            onSaveCategory = viewModel::saveCategory,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun CategoriesContent(
    uiState: CategoriesUiState,
    onAddCategory: () -> Unit,
    onEditCategory: (CategoryUiModel) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismissForm: () -> Unit,
    onNameChanged: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onIconSelected: (String) -> Unit,
    onColorSelected: (String) -> Unit,
    onSaveCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> LoadingState(modifier = modifier)
        uiState.errorMessage != null -> ErrorState(
            title = "Categories unavailable",
            message = uiState.errorMessage,
            modifier = modifier,
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SpendWiseButton(
                    text = "Add category",
                    onClick = onAddCategory,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                        )
                    },
                )
            }
            if (uiState.categories.isEmpty()) {
                item {
                    EmptyState(
                        title = "No categories",
                        message = "Create categories to organize transactions.",
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            } else {
                item { SectionTitle("Expense") }
                items(uiState.categories.filter { it.type == TransactionType.EXPENSE }, key = { it.id }) { category ->
                    CategoryRow(category, onEditCategory, onDeleteCategory)
                }
                item { SectionTitle("Income") }
                items(uiState.categories.filter { it.type == TransactionType.INCOME }, key = { it.id }) { category ->
                    CategoryRow(category, onEditCategory, onDeleteCategory)
                }
            }
        }
    }

    if (uiState.formState.isVisible) {
        CategoryFormDialog(
            formState = uiState.formState,
            onDismiss = onDismissForm,
            onNameChanged = onNameChanged,
            onTypeSelected = onTypeSelected,
            onIconSelected = onIconSelected,
            onColorSelected = onColorSelected,
            onSave = onSaveCategory,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun CategoryRow(
    category: CategoryUiModel,
    onEditCategory: (CategoryUiModel) -> Unit,
    onDeleteCategory: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(category.colorHex.toColor(), CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = category.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (category.isDefault) "Default • ${category.iconName}" else "Custom • ${category.iconName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(onClick = { onEditCategory(category) }) {
                Text(text = "Edit")
            }
            OutlinedButton(onClick = { onDeleteCategory(category.id) }) {
                Text(text = "Delete")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryFormDialog(
    formState: CategoryFormUiState,
    onDismiss: () -> Unit,
    onNameChanged: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onIconSelected: (String) -> Unit,
    onColorSelected: (String) -> Unit,
    onSave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (formState.isEditing) "Edit category" else "New category") },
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
                    TransactionType.entries.forEach { type ->
                        CategoryChip(
                            label = type.name.lowercase().replaceFirstChar { it.titlecase() },
                            selected = formState.type == type,
                            onClick = { onTypeSelected(type) },
                        )
                    }
                }
                Text("Icon", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryIcons.forEach { icon ->
                        CategoryChip(
                            label = icon,
                            selected = formState.iconName == icon,
                            onClick = { onIconSelected(icon) },
                        )
                    }
                }
                Text("Color", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryColors.forEach { color ->
                        CategoryChip(
                            label = color,
                            selected = formState.colorHex == color,
                            onClick = { onColorSelected(color) },
                        )
                    }
                }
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

private fun String.toColor(): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrDefault(Color.Gray)
