package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.BudgetDao
import co.bitfuse.spendwise.core.network.SpendWiseApi
import co.bitfuse.spendwise.core.network.apiCall
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.data.mapper.toRequest
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/**
 * Phase 8B: budgets live on the server, cached in Room per month.
 * `spent` comes from the server (calculated from the transactions on every
 * request), so a refresh after adding a transaction shows the new progress.
 */
class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val api: SpendWiseApi,
    private val json: Json,
    private val dataChanges: DataChangesRepositoryImpl,
) : BudgetRepository {
    override fun observeBudgets(): Flow<List<Budget>> =
        budgetDao.observeBudgets().map { entities -> entities.map { it.toDomain() } }

    override fun observeBudgetsForMonth(month: String): Flow<List<Budget>> =
        budgetDao.observeBudgetsForMonth(month).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getBudget(id: String): Budget? =
        budgetDao.getBudget(id)?.toDomain()

    override suspend fun addBudget(budget: Budget) {
        // 409 if the category already has a budget that month; 422 for an INCOME category.
        val created = apiCall(json) { api.createBudget(budget.toRequest()) }
        budgetDao.insertBudget(created.toEntity())
        dataChanges.markChanged() // the dashboard's budget totals changed
    }

    override suspend fun updateBudget(budget: Budget) {
        val updated = apiCall(json) { api.updateBudget(budget.id, budget.toRequest()) }
        budgetDao.insertBudget(updated.toEntity())
        dataChanges.markChanged()
    }

    override suspend fun deleteBudget(id: String) {
        apiCall(json) { api.deleteBudget(id) }
        budgetDao.deleteBudgetById(id)
        dataChanges.markChanged()
    }

    override suspend fun refreshBudgets(month: String) {
        val budgets = apiCall(json) { api.getBudgets(month) }
        budgetDao.replaceForMonth(month, budgets.map { it.toEntity() })
    }
}
