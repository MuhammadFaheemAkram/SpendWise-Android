package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.BudgetDao
import co.bitfuse.spendwise.core.network.FinanceApiService
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.data.mapper.toEntity
import co.bitfuse.spendwise.domain.model.Budget
import co.bitfuse.spendwise.domain.repository.BudgetRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val apiService: FinanceApiService,
    private val demoDataSeeder: DemoDataSeeder,
) : BudgetRepository {
    override fun observeBudgets(): Flow<List<Budget>> =
        budgetDao.observeBudgets().map { entities -> entities.map { it.toDomain() } }

    override fun observeBudgetsForMonth(month: String): Flow<List<Budget>> =
        budgetDao.observeBudgetsForMonth(month).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getBudget(id: String): Budget? =
        budgetDao.getBudget(id)?.toDomain()

    override suspend fun addBudget(budget: Budget) {
        budgetDao.insertBudget(budget.toEntity())
    }

    override suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget.toEntity())
    }

    override suspend fun deleteBudget(id: String) {
        budgetDao.deleteBudgetById(id)
    }

    override suspend fun refreshBudgets() {
        demoDataSeeder.seedIfNeeded()
        budgetDao.insertBudgets(apiService.getBudgets().map { it.toEntity() })
    }
}
