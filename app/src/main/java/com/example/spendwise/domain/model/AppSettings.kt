package com.example.spendwise.domain.model

data class AppSettings(
    val currencyCode: String = "USD",
    val darkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val monthlyBudgetStartDay: Int = 1,
    val isFirstLaunch: Boolean = true,
    val demoDataInitialized: Boolean = false,
)
