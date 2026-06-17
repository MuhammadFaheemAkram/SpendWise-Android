package com.example.spendwise.domain.usecase.account

import com.example.spendwise.domain.model.Account
import com.example.spendwise.domain.repository.AccountRepository
import javax.inject.Inject

class AddAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(account: Account) {
        accountRepository.addAccount(account)
    }
}
