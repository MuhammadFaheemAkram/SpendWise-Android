package com.example.spendwise.domain.model

data class Transaction(
    val id: String,
    val title: String,
    val amount: Money,
    val type: TransactionType,
    val categoryId: String,
    val accountId: String,
    val date: Long,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
