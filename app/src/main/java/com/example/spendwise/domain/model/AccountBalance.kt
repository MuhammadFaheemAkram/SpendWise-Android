package com.example.spendwise.domain.model

data class AccountBalance(
    val account: Account,
    val calculatedBalance: Money,
    val income: Money,
    val expenses: Money,
)
