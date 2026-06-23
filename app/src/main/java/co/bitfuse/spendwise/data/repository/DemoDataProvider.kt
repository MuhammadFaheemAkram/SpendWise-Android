package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.core.database.entity.AccountEntity
import co.bitfuse.spendwise.core.database.entity.BudgetEntity
import co.bitfuse.spendwise.core.database.entity.CategoryEntity
import co.bitfuse.spendwise.core.database.entity.RecurringTransactionEntity
import co.bitfuse.spendwise.core.database.entity.TransactionEntity
import co.bitfuse.spendwise.core.network.demoAccountDtos
import co.bitfuse.spendwise.core.network.demoBudgetDtos
import co.bitfuse.spendwise.core.network.demoCategoryDtos
import co.bitfuse.spendwise.core.network.demoRecurringTransactionDtos
import co.bitfuse.spendwise.core.network.demoTransactionDtos
import co.bitfuse.spendwise.data.mapper.toEntity
import javax.inject.Inject

class DemoDataProvider @Inject constructor() {
    fun categories(): List<CategoryEntity> = demoCategoryDtos().map { it.toEntity() }
    fun accounts(): List<AccountEntity> = demoAccountDtos().map { it.toEntity() }
    fun budgets(): List<BudgetEntity> = demoBudgetDtos().map { it.toEntity() }
    fun transactions(): List<TransactionEntity> = demoTransactionDtos().map { it.toEntity() }
    fun recurringTransactions(): List<RecurringTransactionEntity> =
        demoRecurringTransactionDtos().map { it.toEntity() }
}
