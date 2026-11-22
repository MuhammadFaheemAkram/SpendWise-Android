package co.bitfuse.spendwise.domain.repository

import co.bitfuse.spendwise.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeBudgets(): Flow<List<Budget>>
    fun observeBudgetsForMonth(month: String): Flow<List<Budget>>
    suspend fun getBudget(id: String): Budget?
    suspend fun addBudget(budget: Budget)
    suspend fun updateBudget(budget: Budget)
    suspend fun deleteBudget(id: String)
    /** Phase 8B: budgets are downloaded one month at a time ("2026-11"). */
    suspend fun refreshBudgets(month: String)
}
