package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject

class RefreshTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke() {
        transactionRepository.refreshTransactions()
    }
}
