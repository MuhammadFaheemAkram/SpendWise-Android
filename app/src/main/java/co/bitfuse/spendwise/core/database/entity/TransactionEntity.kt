package co.bitfuse.spendwise.core.database.entity

import androidx.room.Entity
import java.math.BigDecimal
import androidx.room.Index
import androidx.room.PrimaryKey

// Phase 8: Room is a CACHE of the server's data. No foreign keys: the server
// enforces them, and REPLACE on a parent row would trip a RESTRICT key.
@Entity(
    tableName = "transactions",
    indices = [
        Index("categoryId"),
        Index("accountId"),
        Index("type"),
        Index("date"),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: BigDecimal,
    val currency: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val date: Long,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
