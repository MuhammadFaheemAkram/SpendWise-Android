package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionType
import javax.inject.Inject

class FilterTransactionsUseCase @Inject constructor() {
    operator fun invoke(
        transactions: List<Transaction>,
        type: TransactionType?,
        categoryId: String?,
        accountId: String?,
        startDate: Long?,
        endDate: Long?,
    ): List<Transaction> = transactions.filter { transaction ->
        val matchesType = type == null || transaction.type == type
        val matchesCategory = categoryId == null || transaction.categoryId == categoryId
        val matchesAccount = accountId == null || transaction.accountId == accountId
        val matchesStart = startDate == null || transaction.date >= startDate
        val matchesEnd = endDate == null || transaction.date <= endDate

        matchesType && matchesCategory && matchesAccount && matchesStart && matchesEnd
    }
}
