package com.example.spendwise.core.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.spendwise.core.database.SpendWiseDatabase
import com.example.spendwise.core.database.entity.AccountEntity
import com.example.spendwise.core.database.entity.BudgetEntity
import com.example.spendwise.core.database.entity.CategoryEntity
import com.example.spendwise.core.database.entity.RecurringTransactionEntity
import com.example.spendwise.core.database.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SpendWiseDaoTest {
    private lateinit var database: SpendWiseDatabase
    private lateinit var transactionDao: TransactionDao
    private lateinit var categoryDao: CategoryDao
    private lateinit var accountDao: AccountDao
    private lateinit var budgetDao: BudgetDao
    private lateinit var recurringTransactionDao: RecurringTransactionDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SpendWiseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        transactionDao = database.transactionDao()
        categoryDao = database.categoryDao()
        accountDao = database.accountDao()
        budgetDao = database.budgetDao()
        recurringTransactionDao = database.recurringTransactionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertReadUpdateDeleteTransactions() = runTest {
        seedRequiredRelations()
        transactionDao.insertTransaction(testTransaction(id = "txn-1", title = "Coffee", amount = 4.5))

        assertEquals("Coffee", transactionDao.observeTransactions().first().single().title)

        transactionDao.updateTransaction(
            testTransaction(id = "txn-1", title = "Coffee and bagel", amount = 9.0),
        )

        val updated = transactionDao.getTransaction("txn-1")
        assertEquals("Coffee and bagel", updated?.title)
        assertEquals(9.0, updated?.amount ?: 0.0, 0.0)

        transactionDao.deleteTransactionById("txn-1")

        assertNull(transactionDao.getTransaction("txn-1"))
        assertTrue(transactionDao.observeTransactions().first().isEmpty())
    }

    @Test
    fun filtersTransactionsByCategoryAndType() = runTest {
        seedRequiredRelations()
        transactionDao.insertTransactions(
            listOf(
                testTransaction(id = "txn-food", categoryId = "cat-food", type = "EXPENSE"),
                testTransaction(id = "txn-salary", categoryId = "cat-salary", type = "INCOME"),
            ),
        )

        val foodTransactions = transactionDao.observeTransactionsByCategory("cat-food").first()
        val expenseTransactions = transactionDao.observeTransactionsByType("EXPENSE").first()

        assertEquals(listOf("txn-food"), foodTransactions.map { it.id })
        assertEquals(listOf("txn-food"), expenseTransactions.map { it.id })
    }

    @Test
    fun insertReadCategories() = runTest {
        categoryDao.insertCategory(testExpenseCategory())
        categoryDao.insertCategory(testIncomeCategory())

        val expenseCategories = categoryDao.observeCategoriesByType("EXPENSE").first()

        assertEquals(listOf("cat-food"), expenseCategories.map { it.id })
        assertEquals("Food", categoryDao.getCategory("cat-food")?.name)
    }

    @Test
    fun insertReadAccounts() = runTest {
        accountDao.insertAccount(testAccount())

        val accounts = accountDao.observeAccounts().first()

        assertEquals(listOf("acct-cash"), accounts.map { it.id })
        assertEquals(250.0, accountDao.getAccount("acct-cash")?.balanceAmount ?: 0.0, 0.0)
    }

    @Test
    fun insertReadBudgets() = runTest {
        categoryDao.insertCategory(testExpenseCategory())
        budgetDao.insertBudget(
            BudgetEntity(
                id = "budget-food",
                categoryId = "cat-food",
                month = "2026-06",
                limitAmount = 600.0,
                spentAmount = 120.0,
                currency = "USD",
            ),
        )

        val budgets = budgetDao.observeBudgetsForMonth("2026-06").first()

        assertEquals(listOf("budget-food"), budgets.map { it.id })
        assertEquals(600.0, budgetDao.getBudget("budget-food")?.limitAmount ?: 0.0, 0.0)
    }

    @Test
    fun insertReadRecurringTransactions() = runTest {
        seedRequiredRelations()
        recurringTransactionDao.insertRecurringTransaction(
            RecurringTransactionEntity(
                id = "rec-rent",
                title = "Rent",
                amount = 1_200.0,
                currency = "USD",
                type = "EXPENSE",
                categoryId = "cat-food",
                accountId = "acct-cash",
                frequency = "MONTHLY",
                nextRunDate = 1_780_272_000_000L,
                note = null,
                isEnabled = true,
                createdAt = 1L,
                updatedAt = 1L,
            ),
        )

        val enabled = recurringTransactionDao.observeEnabledRecurringTransactions().first()

        assertEquals(listOf("rec-rent"), enabled.map { it.id })
        assertEquals("MONTHLY", recurringTransactionDao.getRecurringTransaction("rec-rent")?.frequency)
    }

    private suspend fun seedRequiredRelations() {
        categoryDao.insertCategories(listOf(testExpenseCategory(), testIncomeCategory()))
        accountDao.insertAccount(testAccount())
    }

    private fun testExpenseCategory(): CategoryEntity = CategoryEntity(
        id = "cat-food",
        name = "Food",
        type = "EXPENSE",
        iconName = "restaurant",
        colorHex = "#2F855A",
        isDefault = true,
    )

    private fun testIncomeCategory(): CategoryEntity = CategoryEntity(
        id = "cat-salary",
        name = "Salary",
        type = "INCOME",
        iconName = "work",
        colorHex = "#047857",
        isDefault = true,
    )

    private fun testAccount(): AccountEntity = AccountEntity(
        id = "acct-cash",
        name = "Cash",
        type = "CASH",
        balanceAmount = 250.0,
        currency = "USD",
    )

    private fun testTransaction(
        id: String,
        title: String = "Demo transaction",
        amount: Double = 25.0,
        type: String = "EXPENSE",
        categoryId: String = "cat-food",
    ): TransactionEntity = TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        currency = "USD",
        type = type,
        categoryId = categoryId,
        accountId = "acct-cash",
        date = 1_780_272_000_000L,
        note = null,
        createdAt = 1L,
        updatedAt = 1L,
    )
}
