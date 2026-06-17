package com.example.spendwise.domain.usecase.category

import com.example.spendwise.domain.model.Category
import com.example.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject

class AddCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(category: Category) {
        categoryRepository.addCategory(category)
    }
}
