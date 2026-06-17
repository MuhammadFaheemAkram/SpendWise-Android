package com.example.spendwise.domain.model

data class Account(
    val id: String,
    val name: String,
    val type: AccountType,
    val balance: Money,
)
