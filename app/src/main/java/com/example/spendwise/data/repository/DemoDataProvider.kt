package com.example.spendwise.data.repository

import com.example.spendwise.core.database.entity.AccountEntity
import com.example.spendwise.core.database.entity.BudgetEntity
import com.example.spendwise.core.database.entity.CategoryEntity
import com.example.spendwise.core.database.entity.RecurringTransactionEntity
import com.example.spendwise.core.database.entity.TransactionEntity
import com.example.spendwise.core.network.demoAccountDtos
import com.example.spendwise.core.network.demoBudgetDtos
import com.example.spendwise.core.network.demoCategoryDtos
import com.example.spendwise.core.network.demoRecurringTransactionDtos
import com.example.spendwise.core.network.demoTransactionDtos
import com.example.spendwise.data.mapper.toEntity
import javax.inject.Inject

class DemoDataProvider @Inject constructor() {
    fun categories(): List<CategoryEntity> = demoCategoryDtos().map { it.toEntity() }
    fun accounts(): List<AccountEntity> = demoAccountDtos().map { it.toEntity() }
    fun budgets(): List<BudgetEntity> = demoBudgetDtos().map { it.toEntity() }
    fun transactions(): List<TransactionEntity> = demoTransactionDtos().map { it.toEntity() }
    fun recurringTransactions(): List<RecurringTransactionEntity> =
        demoRecurringTransactionDtos().map { it.toEntity() }
}
