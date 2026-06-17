package com.example.spendwise.domain.usecase.budget

import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject

class AddBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(budget: Budget) {
        budgetRepository.addBudget(budget)
    }
}
