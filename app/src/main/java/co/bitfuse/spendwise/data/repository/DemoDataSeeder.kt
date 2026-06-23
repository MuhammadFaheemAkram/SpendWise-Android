package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.dao.AccountDao
import co.bitfuse.spendwise.core.database.dao.BudgetDao
import co.bitfuse.spendwise.core.database.dao.CategoryDao
import co.bitfuse.spendwise.core.database.dao.RecurringTransactionDao
import co.bitfuse.spendwise.core.database.dao.TransactionDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoDataSeeder @Inject constructor(
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val recurringTransactionDao: RecurringTransactionDao,
    private val demoDataProvider: DemoDataProvider,
) {
    suspend fun seedIfNeeded() {
        if (categoryDao.getCategory("cat-food") != null) return
        seedDemoData()
    }

    suspend fun seedDemoData() {
        categoryDao.insertCategories(demoDataProvider.categories())
        accountDao.insertAccounts(demoDataProvider.accounts())
        transactionDao.insertTransactions(demoDataProvider.transactions())
        budgetDao.insertBudgets(demoDataProvider.budgets())
        recurringTransactionDao.insertRecurringTransactions(demoDataProvider.recurringTransactions())
    }

    suspend fun resetDemoData() {
        recurringTransactionDao.deleteAll()
        budgetDao.deleteAll()
        transactionDao.deleteAll()
        accountDao.deleteAll()
        categoryDao.deleteAll()
        seedDemoData()
    }
}
