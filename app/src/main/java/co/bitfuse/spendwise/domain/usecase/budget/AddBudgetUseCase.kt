package co.bitfuse.spendwise.domain.usecase.budget

import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject

class AddBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(budget: Budget) {
        budgetRepository.addBudget(budget)
    }
}
