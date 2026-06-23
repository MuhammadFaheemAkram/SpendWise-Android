package co.bitfuse.spendwise.domain.usecase.recurring

import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.repository.RecurringTransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRecurringTransactionsUseCase @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {
    operator fun invoke(): Flow<List<RecurringTransaction>> =
        recurringTransactionRepository.observeRecurringTransactions()
}
