package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.AccountEntity
import co.bitfuse.spendwise.data.account.AccountDto
import co.bitfuse.spendwise.data.account.AccountRequestDto
import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountType
import co.bitfuse.spendwise.domain.model.Money
import java.math.BigDecimal

/** The API's `openingBalance` is what the app calls the account's `balance` (its starting amount). */
fun AccountDto.toEntity(): AccountEntity = AccountEntity(
    id = id,
    name = name,
    type = type,
    balanceAmount = BigDecimal(openingBalance),
    currency = currency,
)

fun AccountEntity.toDomain(): Account = Account(
    id = id,
    name = name,
    type = runCatching { AccountType.valueOf(type.uppercase()) }.getOrDefault(AccountType.CASH),
    balance = Money(balanceAmount, currency),
)

fun Account.toRequest(): AccountRequestDto = AccountRequestDto(
    name = name,
    type = type.name,
    openingBalance = balance.toApiString(),
    currency = balance.currency,
)
