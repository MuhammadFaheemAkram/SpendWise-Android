package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.ApiSnapshotDao
import co.bitfuse.spendwise.core.database.entity.ApiSnapshotEntity
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.emptyMonthlyReport
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.report.MonthlyReportDto
import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.MonthlyReport
import co.bitfuse.spendwise.domain.repository.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/**
 * Phase 8B: the monthly report comes from GET /reports/monthly (the server
 * does the GROUP BY). The last answer per month is cached in `api_snapshots`
 * for offline reading, like the dashboard.
 */
class ReportRepositoryImpl @Inject constructor(
    private val snapshotDao: ApiSnapshotDao,
    private val api: SpendWiseApi,
    private val json: Json,
) : ReportRepository {

    override fun observeMonthlyReport(month: String): Flow<MonthlyReport> =
        snapshotDao.observe(key(month)).map { snapshot ->
            snapshot?.let { json.decodeFromString(MonthlyReportDto.serializer(), it.json).toDomain() }
                ?: emptyMonthlyReport(month)
        }

    override fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>> =
        observeMonthlyReport(month).map { it.spendingByCategory }

    override fun observeIncomeVsExpense(month: String): Flow<Pair<Money, Money>> =
        observeMonthlyReport(month).map { it.totalIncome to it.totalExpense }

    override suspend fun refreshMonthlyReport(month: String) {
        val dto = apiCall(json) { api.getMonthlyReport(month) }
        snapshotDao.save(
            ApiSnapshotEntity(
                key = key(month),
                json = json.encodeToString(MonthlyReportDto.serializer(), dto),
                savedAt = System.currentTimeMillis(),
            ),
        )
    }

    private fun key(month: String) = "report:$month"
}
