package co.bitfuse.spendwise.domain.repository

import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.model.MonthlyReport
import co.bitfuse.spendwise.domain.model.Money
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun observeMonthlyReport(month: String): Flow<MonthlyReport>
    fun observeSpendingByCategory(month: String): Flow<List<CategorySpending>>
    fun observeIncomeVsExpense(month: String): Flow<Pair<Money, Money>>
}
