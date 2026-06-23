package co.bitfuse.spendwise.domain.usecase.recurring

import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject

class UpdateRecurringTransactionUseCase @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(recurringTransaction: RecurringTransaction) {
        recurringTransactionRepository.updateRecurringTransaction(recurringTransaction)
    }
}
