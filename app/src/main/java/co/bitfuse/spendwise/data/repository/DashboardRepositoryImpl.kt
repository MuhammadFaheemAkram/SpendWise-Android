package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.ApiSnapshotDao
import co.bitfuse.spendwise.core.database.entity.ApiSnapshotEntity
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.emptyDashboard
import co.bitfuse.spendwise.data.mapper.spendingDomain
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.report.DashboardDto
import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.DashboardSummary
import co.bitfuse.spendwise.domain.repository.CategoryRepository
import co.bitfuse.spendwise.domain.repository.DashboardRepository
import co.bitfuse.spendwise.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/**
 * Phase 8B: the dashboard comes from GET /dashboard: the SERVER adds up the
 * month (in the user's time zone, from their budget start day, in their
 * currency). Before, the phone loaded every transaction and summed them in
 * FinanceAggregation.kt, which is gone now.
 *
 * The last answer per month is kept in `api_snapshots`, so the dashboard
 * still shows something offline.
 */
class DashboardRepositoryImpl @Inject constructor(
    private val snapshotDao: ApiSnapshotDao,
    private val api: SpendWiseApi,
    private val json: Json,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository,
) : DashboardRepository {

    private fun observeSnapshot(month: String): Flow<DashboardDto?> =
        snapshotDao.observe(key(month)).map { snapshot ->
            snapshot?.let { json.decodeFromString(DashboardDto.serializer(), it.json) }
        }

    override fun observeDashboardSummary(month: String): Flow<DashboardSummary> =
        observeSnapshot(month).map { dto -> dto?.toDomain() ?: emptyDashboard() }

    override fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>> =
        observeSnapshot(month).map { dto -> dto?.spendingDomain().orEmpty() }

    /**
     * The dashboard is the first screen after login, so it also refreshes the
     * categories (names for the recent transactions) and the settings.
     * The three requests run IN PARALLEL; if one fails, the others are cancelled.
     */
    override suspend fun refreshDashboard(month: String) = coroutineScope {
        val dashboard = async { apiCall(json) { api.getDashboard(month) } }
        val categories = async { categoryRepository.refreshCategories() }
        val settings = async { settingsRepository.refreshSettings() }

        val dto = dashboard.await()
        snapshotDao.save(
            ApiSnapshotEntity(
                key = key(month),
                json = json.encodeToString(DashboardDto.serializer(), dto),
                savedAt = System.currentTimeMillis(),
            ),
        )
        categories.await()
        settings.await()
    }

    private fun key(month: String) = "dashboard:$month"
}
