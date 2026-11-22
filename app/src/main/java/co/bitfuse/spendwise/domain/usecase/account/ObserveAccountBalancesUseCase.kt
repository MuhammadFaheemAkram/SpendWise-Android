package co.bitfuse.spendwise.domain.usecase.account

import co.bitfuse.spendwise.domain.model.AccountBalance
import co.bitfuse.spendwise.domain.repository.AccountRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Phase 8B: replaces CalculateAccountBalanceUseCase. The SERVER calculates
 * each account's income, expenses and balance (one SQL query); the app shows
 * them, highest balance first (the old use case's order).
 */
class ObserveAccountBalancesUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    operator fun invoke(): Flow<List<AccountBalance>> =
        accountRepository.observeAccountBalances().map { balances ->
            balances.sortedByDescending { it.calculatedBalance.amount }
        }
}
