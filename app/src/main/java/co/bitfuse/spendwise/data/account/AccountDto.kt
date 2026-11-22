package co.bitfuse.spendwise.data.account

import kotlinx.serialization.Serializable

/**
 * Phase 8: the API's JSON for an account. Money is a STRING ("3700.00") so it
 * stays exact; the mapper turns it into BigDecimal.
 *
 * `income`, `expenses` and `balance` are calculated by the server (Phase 4).
 * Phase 8A still calculates balances on the phone from the cached
 * transactions; Phase 8B switches the Accounts screen to these values.
 */
@Serializable
data class AccountDto(
    val id: String,
    val name: String,
    val type: String,
    val openingBalance: String,
    val currency: String,
    val income: String = "0.00",
    val expenses: String = "0.00",
    val balance: String = "0.00",
)

/** POST /accounts and PATCH /accounts/{id} (all fields sent on update). */
@Serializable
data class AccountRequestDto(
    val name: String,
    val type: String,
    val openingBalance: String,
    val currency: String,
)
