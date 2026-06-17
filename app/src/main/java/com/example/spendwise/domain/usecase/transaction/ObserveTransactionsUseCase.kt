package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(): Flow<List<Transaction>> =
        transactionRepository.observeTransactions()
}
