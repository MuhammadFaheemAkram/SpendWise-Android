package com.example.spendwise.domain.repository

import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.model.DashboardSummary
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun observeDashboardSummary(month: String): Flow<DashboardSummary>
    fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>>
    suspend fun refreshDashboard()
}
