package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.core.database.entity.RecurringTransactionEntity
import co.bitfuse.spendwise.core.database.entity.TransactionEntity
import co.bitfuse.spendwise.data.transaction.RecurringCreateRequestDto
import co.bitfuse.spendwise.data.transaction.RecurringTransactionDto
import co.bitfuse.spendwise.data.transaction.RecurringUpdateRequestDto
import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.data.transaction.TransactionRequestDto
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.RecurrenceFrequency
import co.bitfuse.spendwise.domain.model.RecurringTransaction
import co.bitfuse.spendwise.domain.model.Transaction
import co.bitfuse.spendwise.domain.model.TransactionType
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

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

// ------------------------------------------------ recurring rules (Phase 8B)
//
// The API's schedule dates are CALENDAR dates ("2026-12-01"); the app keeps
// nextRunDate as epoch millis, so a date becomes local midnight on this phone
// (only used to SHOW the date) and back.

fun String.localDateToEpochMillis(): Long =
    LocalDate.parse(this).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun Long.epochMillisToLocalDate(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate().toString()

fun RecurringTransactionDto.toEntity(): RecurringTransactionEntity = RecurringTransactionEntity(
    id = id,
    title = title,
    amount = BigDecimal(amount),
    currency = currency,
    type = type,
    categoryId = categoryId,
    accountId = accountId,
    frequency = frequency,
    nextRunDate = nextRunDate.localDateToEpochMillis(),
    note = note,
    isEnabled = isEnabled,
    createdAt = createdAt.isoToEpochMillis(),
    updatedAt = updatedAt.isoToEpochMillis(),
)

/** The first occurrence is the app's chosen nextRunDate (one period from today). */
fun RecurringTransaction.toCreateRequest(): RecurringCreateRequestDto = RecurringCreateRequestDto(
    title = title,
    amount = amount.toApiString(),
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    frequency = frequency.name,
    startDate = nextRunDate.epochMillisToLocalDate(),
    note = note,
    isEnabled = isEnabled,
)

/** No dates: an edit never moves the schedule (see RecurringUpdateRequestDto). */
fun RecurringTransaction.toUpdateRequest(): RecurringUpdateRequestDto = RecurringUpdateRequestDto(
    title = title,
    amount = amount.toApiString(),
    type = type.name,
    categoryId = categoryId,
    accountId = accountId,
    frequency = frequency.name,
    note = note,
    isEnabled = isEnabled,
)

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
