package com.example.spendwise.domain.usecase.budget

import com.example.spendwise.domain.model.Budget
import com.example.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    operator fun invoke(month: String): Flow<List<Budget>> =
        budgetRepository.observeBudgetsForMonth(month)
}
