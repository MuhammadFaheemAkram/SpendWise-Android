package co.bitfuse.spendwise.domain.usecase.recurring

import co.bitfuse.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject

class DeleteRecurringTransactionUseCase @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(id: String) {
        recurringTransactionRepository.deleteRecurringTransaction(id)
    }
}
