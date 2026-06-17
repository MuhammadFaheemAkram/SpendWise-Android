package com.example.spendwise.data.account

data class AccountDto(
    val id: String,
    val name: String,
    val type: String,
    val balanceAmount: Double,
    val currency: String,
)
