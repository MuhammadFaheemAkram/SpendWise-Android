package com.example.spendwise.data.transaction

data class RecurringTransactionDto(
    val id: String,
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
