package com.example.spendwise.domain.repository

import com.example.spendwise.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeBudgets(): Flow<List<Budget>>
    fun observeBudgetsForMonth(month: String): Flow<List<Budget>>
    suspend fun getBudget(id: String): Budget?
    suspend fun addBudget(budget: Budget)
    suspend fun updateBudget(budget: Budget)
    suspend fun deleteBudget(id: String)
    suspend fun refreshBudgets()
}
