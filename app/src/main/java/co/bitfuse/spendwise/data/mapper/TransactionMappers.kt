package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.RecurringTransactionEntity
import co.bitfuse.spendwise.core.database.entity.TransactionEntity
import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.data.transaction.TransactionRequestDto
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.RecurrenceFrequency
import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import java.math.BigDecimal
import java.time.Instant
import java.time.OffsetDateTime

/**
 * TIME: the API speaks ISO 8601 text with a time zone ("2026-11-05T12:00:00Z");
 * the app's models keep epoch milliseconds (one Long = one exact moment).
 * OffsetDateTime.parse accepts any offset ("Z", "+05:00"); Instant.toString
 * always writes UTC with "Z", which the API accepts.
 */
fun String.isoToEpochMillis(): Long = OffsetDateTime.parse(this).toInstant().toEpochMilli()

fun Long.epochMillisToIso(): String = Instant.ofEpochMilli(this).toString()

fun TransactionDto.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    title = title,
    amount = BigDecimal(amount), // "84.20" -> exactly 84.20
    currency = currency,
    type = type,
    categoryId = categoryId,
    accountId = accountId,
    date = occurredAt.isoToEpochMillis(),
    note = note,
    createdAt = createdAt.isoToEpochMillis(),
    updatedAt = updatedAt.isoToEpochMillis(),
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    title = title,
    amount = Money(amount, currency),
    type = type.toTransactionType(),
    categoryId = categoryId,
    accountId = accountId,
    date = date,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

/** Create and update send the same fields. No id (the server makes it) and no currency (from the account). */
fun Transaction.toRequest(): TransactionRequestDto = TransactionRequestDto(
    title = title,
    amount = amount.toApiString(),
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    occurredAt = date.epochMillisToIso(),
    note = note,
)

// Phase 8A: recurring transactions are still stored only on the phone (Phase 8B: the API).

fun RecurringTransactionEntity.toDomain(): RecurringTransaction = RecurringTransaction(
    id = id,
    title = title,
    amount = Money(amount, currency),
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
