package com.example.spendwise.domain.model

data class Money(
    val amount: Double,
    val currency: String,
) {
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Cannot add money with different currencies." }
        return copy(amount = amount + other.amount)
    }

    operator fun minus(other: Money): Money {
        require(currency == other.currency) { "Cannot subtract money with different currencies." }
        return copy(amount = amount - other.amount)
    }

    companion object {
        fun zero(currency: String = "USD"): Money = Money(amount = 0.0, currency = currency)
    }
}
