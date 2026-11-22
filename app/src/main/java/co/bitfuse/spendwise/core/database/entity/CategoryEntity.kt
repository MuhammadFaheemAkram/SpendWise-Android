package co.bitfuse.spendwise.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Phase 8: Room is a CACHE of the server's data. No foreign keys: the server
// enforces them, and REPLACE on a parent row would trip a RESTRICT key.
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean,
)
