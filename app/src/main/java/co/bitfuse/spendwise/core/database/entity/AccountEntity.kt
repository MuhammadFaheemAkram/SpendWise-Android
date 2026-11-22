package co.bitfuse.spendwise.core.database.entity

import androidx.room.Entity
import java.math.BigDecimal
import androidx.room.PrimaryKey

// Phase 8: Room is a CACHE of the server's data. No foreign keys: the server
// enforces them, and REPLACE on a parent row would trip a RESTRICT key.
@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val balanceAmount: BigDecimal,
    val currency: String,
    // Phase 8B: the server's live totals for this account (a snapshot,
    // refreshed with the accounts). Before, the phone summed every transaction.
    val incomeAmount: BigDecimal = BigDecimal.ZERO,
    val expensesAmount: BigDecimal = BigDecimal.ZERO,
    val currentBalance: BigDecimal = BigDecimal.ZERO,
)
