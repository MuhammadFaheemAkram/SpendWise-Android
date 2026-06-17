package com.example.spendwise.domain.usecase.recurring

import com.example.spendwise.domain.model.RecurringTransaction
import com.example.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject

class UpdateRecurringTransactionUseCase @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(recurringTransaction: RecurringTransaction) {
        recurringTransactionRepository.updateRecurringTransaction(recurringTransaction)
    }
}
