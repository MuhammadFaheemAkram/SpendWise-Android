package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.model.Transaction
import javax.inject.Inject

class SearchTransactionsUseCase @Inject constructor() {
    operator fun invoke(
        transactions: List<Transaction>,
        query: String,
    ): List<Transaction> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isBlank()) return transactions

        return transactions.filter { transaction ->
            transaction.title.contains(normalizedQuery, ignoreCase = true) ||
                transaction.note.orEmpty().contains(normalizedQuery, ignoreCase = true)
        }
    }
}
