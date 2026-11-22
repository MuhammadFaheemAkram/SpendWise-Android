package co.bitfuse.spendwise.domain.usecase.account

import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountType
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class AccountUseCasesTest {
    @Test
    fun addUpdateDeleteAccount_delegateToRepository() = runTest {
        val repository = FakeAccountRepository()
        val addUseCase = AddAccountUseCase(repository)
        val updateUseCase = UpdateAccountUseCase(repository)
        val deleteUseCase = DeleteAccountUseCase(repository)

        addUseCase(testAccount("acct-custom", "Savings"))
        updateUseCase(testAccount("acct-custom", "Emergency"))
        deleteUseCase("acct-custom")

        assertNull(repository.getAccount("acct-custom"))
        assertEquals(listOf("add:Savings", "update:Emergency", "delete:acct-custom"), repository.events)
    }

    private fun testAccount(id: String, name: String): Account =
        Account(
            id = id,
            name = name,
            type = AccountType.BANK,
            balance = Money(amount = BigDecimal("100.00"), currency = "USD"),
        )

    private class FakeAccountRepository : AccountRepository {
        val events = mutableListOf<String>()
        private val accounts = mutableMapOf<String, Account>()
        private val flow = MutableStateFlow<List<Account>>(emptyList())

        override fun observeAccounts(): Flow<List<Account>> = flow
        override suspend fun getAccount(id: String): Account? = accounts[id]

        override suspend fun addAccount(account: Account) {
            events += "add:${account.name}"
            accounts[account.id] = account
            flow.value = accounts.values.toList()
        }

        override suspend fun updateAccount(account: Account) {
            events += "update:${account.name}"
            accounts[account.id] = account
            flow.value = accounts.values.toList()
        }

        override suspend fun deleteAccount(id: String) {
            events += "delete:$id"
            accounts.remove(id)
            flow.value = accounts.values.toList()
        }

        override suspend fun refreshAccounts() = Unit

        override fun observeAccountBalances() = kotlinx.coroutines.flow.flowOf(emptyList<co.bitfuse.spendwise.domain.model.AccountBalance>())
    }
}
