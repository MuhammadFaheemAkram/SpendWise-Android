package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.AccountEntity
import co.bitfuse.spendwise.data.account.AccountDto
import co.bitfuse.spendwise.domain.model.Account
import co.bitfuse.spendwise.domain.model.AccountType
import co.bitfuse.spendwise.domain.model.Money

fun AccountDto.toEntity(): AccountEntity = AccountEntity(
    id = id,
    name = name,
    type = type,
    balanceAmount = balanceAmount,
    currency = currency,
)

fun AccountEntity.toDomain(): Account = Account(
    id = id,
    name = name,
    type = runCatching { AccountType.valueOf(type.uppercase()) }.getOrDefault(AccountType.CASH),
    balance = Money(amount = balanceAmount, currency = currency),
)

fun Account.toEntity(): AccountEntity = AccountEntity(
    id = id,
    name = name,
    type = type.name,
    balanceAmount = balance.amount,
    currency = balance.currency,
)
