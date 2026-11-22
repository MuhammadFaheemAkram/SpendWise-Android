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
)
