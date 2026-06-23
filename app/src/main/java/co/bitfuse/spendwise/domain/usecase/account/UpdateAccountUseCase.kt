package co.bitfuse.spendwise.domain.usecase.account

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.repository.AccountRepository
import javax.inject.Inject

class UpdateAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(account: Account) {
        accountRepository.updateAccount(account)
    }
}
