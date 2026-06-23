package co.bitfuse.spendwise.domain.usecase.transaction

import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(id: String) {
        transactionRepository.deleteTransaction(id)
    }
}
