package com.example.spendwise.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recurring_transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("categoryId"),
        Index("accountId"),
        Index("isEnabled"),
        Index("nextRunDate"),
    ],
)
data class RecurringTransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val currency: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val frequency: String,
    val nextRunDate: Long,
    val note: String?,
    val isEnabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
