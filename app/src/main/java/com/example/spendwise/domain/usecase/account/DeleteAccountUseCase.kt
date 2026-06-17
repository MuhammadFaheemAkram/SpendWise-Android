package com.example.spendwise.domain.usecase.account

import com.example.spendwise.domain.repository.AccountRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(id: String) {
        accountRepository.deleteAccount(id)
    }
}
