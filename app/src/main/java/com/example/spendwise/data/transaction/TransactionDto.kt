package com.example.spendwise.data.transaction

data class TransactionDto(
    val id: String,
    val title: String,
    val amount: Double,
    val currency: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val date: Long,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

data class CreateTransactionRequestDto(
    val title: String,
    val amount: Double,
    val currency: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val date: Long,
    val note: String?,
)

data class UpdateTransactionRequestDto(
    val title: String,
    val amount: Double,
    val currency: String,
    val type: String,
    val categoryId: String,
    val accountId: String,
    val date: Long,
    val note: String?,
)
