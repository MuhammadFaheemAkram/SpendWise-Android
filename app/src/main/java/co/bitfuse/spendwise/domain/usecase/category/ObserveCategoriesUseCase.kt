package co.bitfuse.spendwise.domain.usecase.category

import co.bitfuse.spendwise.domain.model.Category
import co.bitfuse.spendwise.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    operator fun invoke(): Flow<List<Category>> = categoryRepository.observeCategories()
}
