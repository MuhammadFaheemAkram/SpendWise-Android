package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.RecurringTransactionEntity
import co.bitfuse.spendwise.core.database.entity.TransactionEntity
import co.bitfuse.spendwise.data.transaction.CreateTransactionRequestDto
import co.bitfuse.spendwise.data.transaction.RecurringTransactionDto
import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.data.transaction.UpdateTransactionRequestDto
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.RecurrenceFrequency
import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType

fun TransactionDto.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    title = title,
    amount = amount,
    currency = currency,
    type = type,
    categoryId = categoryId,
    accountId = accountId,
    date = date,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    title = title,
    amount = Money(amount = amount, currency = currency),
    type = type.toTransactionType(),
    categoryId = categoryId,
    accountId = accountId,
    date = date,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    title = title,
    amount = amount.amount,
    currency = amount.currency,
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    date = date,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Transaction.toCreateRequestDto(): CreateTransactionRequestDto = CreateTransactionRequestDto(
    title = title,
    amount = amount.amount,
    currency = amount.currency,
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    date = date,
    note = note,
)

fun Transaction.toUpdateRequestDto(): UpdateTransactionRequestDto = UpdateTransactionRequestDto(
    title = title,
    amount = amount.amount,
    currency = amount.currency,
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    date = date,
    note = note,
)

fun RecurringTransactionDto.toEntity(): RecurringTransactionEntity = RecurringTransactionEntity(
    id = id,
    title = title,
    amount = amount,
    currency = currency,
    type = type,
    categoryId = categoryId,
    accountId = accountId,
    frequency = frequency,
    nextRunDate = nextRunDate,
    note = note,
    isEnabled = isEnabled,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RecurringTransactionEntity.toDomain(): RecurringTransaction = RecurringTransaction(
    id = id,
    title = title,
    amount = Money(amount = amount, currency = currency),
    type = type.toTransactionType(),
    categoryId = categoryId,
    accountId = accountId,
    frequency = frequency.toRecurrenceFrequency(),
    nextRunDate = nextRunDate,
    note = note,
    isEnabled = isEnabled,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RecurringTransaction.toEntity(): RecurringTransactionEntity = RecurringTransactionEntity(
    id = id,
    title = title,
    amount = amount.amount,
    currency = amount.currency,
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    frequency = frequency.name,
    nextRunDate = nextRunDate,
    note = note,
    isEnabled = isEnabled,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

private fun String.toTransactionType(): TransactionType =
    runCatching { TransactionType.valueOf(uppercase()) }.getOrDefault(TransactionType.EXPENSE)

private fun String.toRecurrenceFrequency(): RecurrenceFrequency =
    runCatching { RecurrenceFrequency.valueOf(uppercase()) }.getOrDefault(RecurrenceFrequency.MONTHLY)
