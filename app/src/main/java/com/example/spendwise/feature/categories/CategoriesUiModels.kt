package com.example.spendwise.feature.categories

import com.example.spendwise.domain.model.TransactionType

data class CategoriesUiState(
    val isLoading: Boolean = true,
    val categories: List<CategoryUiModel> = emptyList(),
    val formState: CategoryFormUiState = CategoryFormUiState(),
    val errorMessage: String? = null,
)

data class CategoryUiModel(
    val id: String,
    val name: String,
    val type: TransactionType,
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean,
)

data class CategoryFormUiState(
    val isVisible: Boolean = false,
    val categoryId: String? = null,
    val name: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val iconName: String = "category",
    val colorHex: String = "#2F855A",
    val nameError: String? = null,
    val isSaving: Boolean = false,
) {
    val isEditing: Boolean
        get() = categoryId != null
}

sealed interface CategoriesEffect {
    data class ShowSnackbar(val message: String) : CategoriesEffect
}
