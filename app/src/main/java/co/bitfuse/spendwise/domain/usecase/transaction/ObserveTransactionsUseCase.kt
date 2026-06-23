package co.bitfuse.spendwise.domain.usecase.transaction

import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(): Flow<List<Transaction>> =
        transactionRepository.observeTransactions()
}
