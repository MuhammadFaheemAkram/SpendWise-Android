package co.bitfuse.spendwise.domain.usecase.transaction

import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.repository.TransactionRepository
import javax.inject.Inject

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transaction: Transaction) {
        transactionRepository.updateTransaction(transaction)
    }
}
