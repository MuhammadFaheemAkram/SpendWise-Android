package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject

class RefreshBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke() {
        budgetRepository.refreshBudgets()
    }
}
