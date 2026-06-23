package co.bitfuse.spendwise.domain.usecase.category

import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject

class UpdateCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(category: Category) {
        categoryRepository.updateCategory(category)
    }
}
