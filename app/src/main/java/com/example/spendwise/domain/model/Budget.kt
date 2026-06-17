package com.example.spendwise.domain.model

data class Budget(
    val id: String,
    val categoryId: String,
    val month: String,
    val limit: Money,
    val spent: Money,
)
