package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.BudgetDao
import co.bitfuse.spendwise.core.database.dao.CategoryDao
import co.bitfuse.spendwise.core.database.dao.TransactionDao
import co.bitfuse.spendwise.data.mapper.toDomain
import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.DashboardSummary
import co.bitfuse.spendwise.domain.repository.AccountRepository
import co.bitfuse.spendwise.domain.repository.CategoryRepository
import co.bitfuse.spendwise.domain.repository.DashboardRepository
import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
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

    /**
     * Phase 8A: the dashboard is still CALCULATED on the phone, from the
     * cached categories and transactions, so "refresh" means: download those.
     * (Before Phase 8 this only seeded demo data. Turning it into a no-op
     * left the dashboard empty after login, until the Transactions tab was
     * opened. The emulator run caught it.) Phase 8B replaces this with GET /dashboard.
     *
     * coroutineScope + async: the three downloads run AT THE SAME TIME, and
     * if one fails, the others are cancelled and the error reaches the ViewModel.
     */
    override suspend fun refreshDashboard() = coroutineScope {
        val categories = async { categoryRepository.refreshCategories() }
        val accounts = async { accountRepository.refreshAccounts() }
        val transactions = async { transactionRepository.refreshTransactions() }
        categories.await()
        accounts.await()
        transactions.await()
    }
}
