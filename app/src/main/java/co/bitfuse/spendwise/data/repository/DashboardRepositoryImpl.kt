package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.BudgetDao
import co.bitfuse.spendwise.core.database.dao.CategoryDao
import co.bitfuse.spendwise.core.database.dao.TransactionDao
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.DashboardSummary
import co.bitfuse.spendwise.domain.repository.DashboardRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val demoDataSeeder: DemoDataSeeder,
) : DashboardRepository {
    override fun observeDashboardSummary(month: String): Flow<DashboardSummary> =
        combine(
            transactionDao.observeTransactions(),
            budgetDao.observeBudgetsForMonth(month),
            categoryDao.observeCategories(),
        ) { transactionEntities, budgetEntities, categoryEntities ->
            buildDashboardSummary(
                month = month,
                transactions = transactionEntities.map { it.toDomain() },
                budgets = budgetEntities.map { it.toDomain() },
                categories = categoryEntities.map { it.toDomain() },
            )
        }

    override fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>> =
        combine(
            transactionDao.observeTransactions(),
            categoryDao.observeCategories(),
        ) { transactionEntities, categoryEntities ->
            transactionEntities
                .map { it.toDomain() }
                .forMonth(month)
                .spendingByCategory(categoryEntities.map { it.toDomain() })
        }

    override suspend fun refreshDashboard() {
        demoDataSeeder.seedIfNeeded()
    }
}
