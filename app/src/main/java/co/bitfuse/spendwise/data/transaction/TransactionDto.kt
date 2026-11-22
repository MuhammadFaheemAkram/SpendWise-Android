package co.bitfuse.spendwise.data.transaction

import kotlinx.serialization.Serializable

/**
 * Phase 8: the API's JSON for a transaction.
 *   amount       "84.20"                 (a string: exact money)
 *   occurredAt   "2026-11-05T12:00:00Z"  (ISO 8601 with a time zone; the API answers in UTC)
 * The app's domain model keeps epoch millis; the mapper converts.
 */
@Serializable
data class TransactionDto(
    val id: String,
    val title: String,
    val amount: String,
    val currency: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val occurredAt: String,
    val note: String? = null,
    val recurringTransactionId: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

/** One page of GET /transactions: {"items": [...], "total": 57, "limit": 100, "offset": 0} */
@Serializable
data class TransactionPageDto(
    val items: List<TransactionDto>,
    val total: Int,
    val limit: Int,
    val offset: Int,
)

/** POST /transactions and PATCH /transactions/{id} (all editable fields sent). */
@Serializable
data class TransactionRequestDto(
    val title: String,
    val amount: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val occurredAt: String,
    val note: String?,
)
