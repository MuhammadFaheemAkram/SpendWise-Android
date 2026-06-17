package com.example.spendwise.data.repository

import com.example.spendwise.core.database.dao.CategoryDao
import com.example.spendwise.core.database.dao.TransactionDao
import com.example.spendwise.data.mapper.toDomain
import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.model.MonthlyReport
import com.example.spendwise.domain.model.Money
import com.example.spendwise.domain.repository.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ReportRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
) : ReportRepository {
    override fun observeMonthlyReport(month: String): Flow<MonthlyReport> =
        combine(
            transactionDao.observeTransactions(),
            categoryDao.observeCategories(),
        ) { transactionEntities, categoryEntities ->
            buildMonthlyReport(
                month = month,
                transactions = transactionEntities.map { it.toDomain() },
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

    override fun observeIncomeVsExpense(month: String): Flow<Pair<Money, Money>> =
        transactionDao.observeTransactions().combine(categoryDao.observeCategories()) { transactionEntities, _ ->
            val monthTransactions = transactionEntities.map { it.toDomain() }.forMonth(month)
            monthTransactions.totalForType(com.example.spendwise.domain.model.TransactionType.INCOME) to
                monthTransactions.totalForType(com.example.spendwise.domain.model.TransactionType.EXPENSE)
        }
}
