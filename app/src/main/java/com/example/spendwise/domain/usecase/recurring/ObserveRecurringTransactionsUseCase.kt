package com.example.spendwise.domain.usecase.recurring

import com.example.spendwise.domain.model.RecurringTransaction
import com.example.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRecurringTransactionsUseCase @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {
    operator fun invoke(): Flow<List<RecurringTransaction>> =
        recurringTransactionRepository.observeRecurringTransactions()
}
