package co.bitfuse.spendwise.domain.usecase.account

import co.bitfuse.spendwise.domain.repository.AccountRepository
import javax.inject.Inject

class RefreshAccountsUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke() {
        accountRepository.refreshAccounts()
    }
}
