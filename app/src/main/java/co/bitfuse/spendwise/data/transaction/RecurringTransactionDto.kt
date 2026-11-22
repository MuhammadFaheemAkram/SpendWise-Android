package co.bitfuse.spendwise.data.transaction

import kotlinx.serialization.Serializable

/**
 * Phase 8B: the API's JSON for a recurring rule. Dates are CALENDAR dates
 * ("2026-12-01"), not moments: "rent on the 1st" is a day in the user's
 * calendar. The server's scheduler creates the real transactions.
 */
@Serializable
data class RecurringTransactionDto(
    val id: String,
    val title: String,
    val amount: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val currency: String,
    val frequency: String,
    val startDate: String,
    val nextRunDate: String,
    val runCount: Int,
    val note: String? = null,
    val isEnabled: Boolean,
    val createdAt: String,
    val updatedAt: String,
)

/** POST /recurring-transactions */
@Serializable
data class RecurringCreateRequestDto(
    val title: String,
    val amount: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val frequency: String,
    val startDate: String,
    val note: String?,
    val isEnabled: Boolean,
)

/**
 * PATCH /recurring-transactions/{id}. No startDate on purpose: editing a
 * rule must not move its schedule. (The old app recomputed nextRunDate on
 * EVERY edit or toggle, so renaming "Rent" silently pushed it a month.)
 * The server handles frequency changes and re-enabling correctly.
 */
@Serializable
data class RecurringUpdateRequestDto(
    val title: String,
    val amount: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val frequency: String,
    val note: String?,
    val isEnabled: Boolean,
)
