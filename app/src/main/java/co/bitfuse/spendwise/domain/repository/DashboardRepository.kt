package co.bitfuse.spendwise.domain.repository

import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.DashboardSummary
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun observeDashboardSummary(month: String): Flow<DashboardSummary>
    fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>>
    suspend fun refreshDashboard()
}
