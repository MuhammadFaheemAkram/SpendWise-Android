package co.bitfuse.spendwise.domain.usecase.transaction

import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject

class RefreshTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke() {
        transactionRepository.refreshTransactions()
    }
}
