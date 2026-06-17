package com.example.spendwise.domain.repository

import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.model.MonthlyReport
import com.example.spendwise.domain.model.Money
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun observeMonthlyReport(month: String): Flow<MonthlyReport>
    fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>>
    fun observeIncomeVsExpense(month: String): Flow<Pair<Money, Money>>
}
