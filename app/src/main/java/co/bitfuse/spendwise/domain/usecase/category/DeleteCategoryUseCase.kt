package co.bitfuse.spendwise.domain.usecase.category

import co.bitfuse.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(id: String) {
        categoryRepository.deleteCategory(id)
    }
}
