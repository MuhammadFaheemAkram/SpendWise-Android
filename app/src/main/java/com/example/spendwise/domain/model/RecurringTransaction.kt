package com.example.spendwise.domain.model

data class RecurringTransaction(
    val id: String,
    val title: String,
    val amount: Money,
    val type: TransactionType,
    val categoryId: String,
    val accountId: String,
    val frequency: RecurrenceFrequency,
    val nextRunDate: Long,
    val note: String?,
    val isEnabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
