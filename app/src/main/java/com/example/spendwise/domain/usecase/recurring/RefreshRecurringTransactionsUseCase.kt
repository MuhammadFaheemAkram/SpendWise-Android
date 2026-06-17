package com.example.spendwise.domain.usecase.recurring

import com.example.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject

class RefreshRecurringTransactionsUseCase @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {
    suspend operator fun invoke() {
        recurringTransactionRepository.refreshRecurringTransactions()
    }
}
