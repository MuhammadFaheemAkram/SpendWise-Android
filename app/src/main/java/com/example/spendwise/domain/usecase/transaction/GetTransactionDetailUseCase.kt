package com.example.spendwise.domain.usecase.transaction

import com.example.spendwise.domain.model.Transaction
import com.example.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionDetailUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(id: String): Transaction? =
        transactionRepository.getTransaction(id)
}
