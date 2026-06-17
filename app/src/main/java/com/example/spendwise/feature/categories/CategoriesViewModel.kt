package com.example.spendwise.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.model.TransactionType
import com.example.spendwise.domain.usecase.category.AddCategoryUseCase
import com.example.spendwise.domain.usecase.category.DeleteCategoryUseCase
import com.example.spendwise.domain.usecase.category.ObserveCategoriesUseCase
import com.example.spendwise.domain.usecase.category.RefreshCategoriesUseCase
import com.example.spendwise.domain.usecase.category.UpdateCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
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

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    private val refreshCategoriesUseCase: RefreshCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
) : ViewModel() {
    private val formState = MutableStateFlow(CategoryFormUiState())
    private val errorMessage = MutableStateFlow<String?>(null)
    private val effectChannel = Channel<CategoriesEffect>(Channel.BUFFERED)

    val uiState = combine(
        observeCategoriesUseCase(),
        formState,
        errorMessage,
    ) { categories, form, error ->
        CategoriesUiState(
            isLoading = false,
            categories = categories.map {
                CategoryUiModel(
                    id = it.id,
                    name = it.name,
                    type = it.type,
                    iconName = it.iconName,
                    colorHex = it.colorHex,
                    isDefault = it.isDefault,
                )
            },
            formState = form,
            errorMessage = error,
        )
    }
        .catch { throwable ->
            emit(CategoriesUiState(isLoading = false, errorMessage = throwable.message ?: "Unable to load categories."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoriesUiState(),
        )

    val effects = effectChannel.receiveAsFlow()

    init {
        refreshCategories()
    }

    fun startCreateCategory() {
        formState.update { CategoryFormUiState(isVisible = true) }
    }

    fun startEditCategory(category: CategoryUiModel) {
        formState.update {
            CategoryFormUiState(
                isVisible = true,
                categoryId = category.id,
                name = category.name,
                type = category.type,
                iconName = category.iconName,
                colorHex = category.colorHex,
            )
        }
    }

    fun dismissForm() {
        formState.update { CategoryFormUiState() }
    }

    fun updateName(name: String) {
        formState.update { it.copy(name = name, nameError = null) }
    }

    fun selectType(type: TransactionType) {
        formState.update { it.copy(type = type) }
    }

    fun selectIcon(iconName: String) {
        formState.update { it.copy(iconName = iconName) }
    }

    fun selectColor(colorHex: String) {
        formState.update { it.copy(colorHex = colorHex) }
    }

    fun saveCategory() {
        viewModelScope.launch {
            val form = formState.value
            if (form.name.isBlank()) {
                formState.update { it.copy(nameError = "Enter a category name") }
                return@launch
            }

            formState.update { it.copy(isSaving = true) }
            val category = Category(
                id = form.categoryId ?: UUID.randomUUID().toString(),
                name = form.name.trim(),
                type = form.type,
                iconName = form.iconName,
                colorHex = form.colorHex,
                isDefault = false,
            )

            runCatching {
                if (form.isEditing) updateCategoryUseCase(category) else addCategoryUseCase(category)
            }.onSuccess {
                effectChannel.send(CategoriesEffect.ShowSnackbar(if (form.isEditing) "Category updated" else "Category created"))
                formState.update { CategoryFormUiState() }
            }.onFailure { throwable ->
                effectChannel.send(CategoriesEffect.ShowSnackbar(throwable.message ?: "Unable to save category"))
                formState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            runCatching { deleteCategoryUseCase(id) }
                .onSuccess { effectChannel.send(CategoriesEffect.ShowSnackbar("Category deleted")) }
                .onFailure { throwable ->
                    effectChannel.send(CategoriesEffect.ShowSnackbar(throwable.message ?: "Unable to delete category"))
                }
        }
    }

    private fun refreshCategories() {
        viewModelScope.launch {
            runCatching { refreshCategoriesUseCase() }
                .onFailure { throwable ->
                    errorMessage.update { throwable.message ?: "Unable to refresh categories." }
                }
        }
    }
}
