package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    operator fun invoke(month: String): Flow<List<Budget>> =
        budgetRepository.observeBudgetsForMonth(month)
}
