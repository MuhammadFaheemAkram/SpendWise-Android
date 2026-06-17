package com.example.spendwise.domain.usecase.category

import com.example.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject

class RefreshCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke() {
        categoryRepository.refreshCategories()
    }
}
