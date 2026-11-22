package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject

class RefreshBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    /** `month` = "2026-11" (Phase 8B: budgets are downloaded per month). */
    suspend operator fun invoke(month: String) {
        budgetRepository.refreshBudgets(month)
    }
}
