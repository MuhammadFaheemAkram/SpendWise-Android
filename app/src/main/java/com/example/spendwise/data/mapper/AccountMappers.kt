package com.example.spendwise.data.mapper

import com.example.spendwise.core.database.entity.AccountEntity
import com.example.spendwise.data.account.AccountDto
import com.example.spendwise.domain.model.Account
import com.example.spendwise.domain.model.AccountType
import com.example.spendwise.domain.model.Money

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
