package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.model.TransactionSortOption
import javax.inject.Inject

class SortTransactionsUseCase @Inject constructor() {
    operator fun invoke(
        transactions: List<Transaction>,
        sortOption: TransactionSortOption,
    ): List<Transaction> = when (sortOption) {
        TransactionSortOption.NEWEST -> transactions.sortedWith(
            compareByDescending<Transaction> { it.date }.thenByDescending { it.createdAt },
        )

        TransactionSortOption.OLDEST -> transactions.sortedWith(
            compareBy<Transaction> { it.date }.thenBy { it.createdAt },
        )

        TransactionSortOption.HIGHEST_AMOUNT -> transactions.sortedByDescending { it.amount.amount }
        TransactionSortOption.LOWEST_AMOUNT -> transactions.sortedBy { it.amount.amount }
    }
}
