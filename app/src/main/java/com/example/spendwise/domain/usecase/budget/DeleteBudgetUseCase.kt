package com.example.spendwise.domain.usecase.budget

import com.example.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject

class DeleteBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(id: String) {
        budgetRepository.deleteBudget(id)
    }
}
