package co.bitfuse.spendwise.core.database.entity

import androidx.room.Entity
import java.math.BigDecimal
import androidx.room.Index
import androidx.room.PrimaryKey

// Phase 8: Room is a CACHE of the server's data. No foreign keys: the server
// enforces them, and REPLACE on a parent row would trip a RESTRICT key.
@Entity(
    tableName = "budgets",
    indices = [
        Index("categoryId"),
        Index(value = ["categoryId", "month"], unique = true),
        Index("month"),
    ],
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val month: String,
    val limitAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val currency: String,
)
