package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transaction: Transaction) {
        transactionRepository.updateTransaction(transaction)
    }
}
