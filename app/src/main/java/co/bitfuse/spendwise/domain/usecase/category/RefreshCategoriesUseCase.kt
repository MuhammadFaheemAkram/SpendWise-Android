package co.bitfuse.spendwise.domain.usecase.category

import co.bitfuse.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject

class RefreshCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke() {
        categoryRepository.refreshCategories()
    }
}
