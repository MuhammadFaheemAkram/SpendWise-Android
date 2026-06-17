package com.example.spendwise.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import com.example.spendwise.core.designsystem.component.SpendWiseNavigationItem

sealed class SpendWiseRoute(
    val route: String,
    val title: String,
) {
    data object Dashboard : SpendWiseRoute("dashboard", "Dashboard")
    data object Transactions : SpendWiseRoute("transactions", "Transactions")
    data object AddTransaction : SpendWiseRoute("add_transaction", "Add transaction")
    data object TransactionDetail : SpendWiseRoute("transaction_detail/{transactionId}", "Transaction detail") {
        const val ARG_TRANSACTION_ID = "transactionId"

        fun createRoute(transactionId: String): String = "transaction_detail/$transactionId"
    }

    data object Budgets : SpendWiseRoute("budgets", "Budgets")
    data object Categories : SpendWiseRoute("categories", "Categories")
    data object Accounts : SpendWiseRoute("accounts", "Accounts")
    data object Reports : SpendWiseRoute("reports", "Reports")
    data object Recurring : SpendWiseRoute("recurring", "Recurring")
    data object Settings : SpendWiseRoute("settings", "Settings")
    data object About : SpendWiseRoute("about", "About")
}

val bottomNavigationItems = listOf(
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Dashboard.route,
        label = SpendWiseRoute.Dashboard.title,
        icon = Icons.Outlined.Dashboard,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Transactions.route,
        label = SpendWiseRoute.Transactions.title,
        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Budgets.route,
        label = SpendWiseRoute.Budgets.title,
        icon = Icons.Outlined.Savings,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Reports.route,
        label = SpendWiseRoute.Reports.title,
        icon = Icons.Outlined.PieChart,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Settings.route,
        label = SpendWiseRoute.Settings.title,
        icon = Icons.Outlined.Settings,
    ),
)

val drawerNavigationItems = listOf(
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Dashboard.route,
        label = SpendWiseRoute.Dashboard.title,
        icon = Icons.Outlined.Dashboard,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Transactions.route,
        label = SpendWiseRoute.Transactions.title,
        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Categories.route,
        label = SpendWiseRoute.Categories.title,
        icon = Icons.Outlined.Category,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Accounts.route,
        label = SpendWiseRoute.Accounts.title,
        icon = Icons.Outlined.AccountBalanceWallet,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Recurring.route,
        label = SpendWiseRoute.Recurring.title,
        icon = Icons.Outlined.Repeat,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Reports.route,
        label = SpendWiseRoute.Reports.title,
        icon = Icons.Outlined.PieChart,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.Settings.route,
        label = SpendWiseRoute.Settings.title,
        icon = Icons.Outlined.Settings,
    ),
    SpendWiseNavigationItem(
        route = SpendWiseRoute.About.route,
        label = SpendWiseRoute.About.title,
        icon = Icons.Outlined.Info,
    ),
)

val addTransactionNavigationItem = SpendWiseNavigationItem(
    route = SpendWiseRoute.AddTransaction.route,
    label = SpendWiseRoute.AddTransaction.title,
    icon = Icons.Outlined.Add,
)

val topLevelRoutes = (bottomNavigationItems + drawerNavigationItems)
    .map { it.route }
    .toSet()

fun titleForRoute(route: String?): String = when (route) {
    SpendWiseRoute.Dashboard.route -> SpendWiseRoute.Dashboard.title
    SpendWiseRoute.Transactions.route -> SpendWiseRoute.Transactions.title
    SpendWiseRoute.AddTransaction.route -> SpendWiseRoute.AddTransaction.title
    SpendWiseRoute.TransactionDetail.route -> SpendWiseRoute.TransactionDetail.title
    SpendWiseRoute.Budgets.route -> SpendWiseRoute.Budgets.title
    SpendWiseRoute.Categories.route -> SpendWiseRoute.Categories.title
    SpendWiseRoute.Accounts.route -> SpendWiseRoute.Accounts.title
    SpendWiseRoute.Reports.route -> SpendWiseRoute.Reports.title
    SpendWiseRoute.Recurring.route -> SpendWiseRoute.Recurring.title
    SpendWiseRoute.Settings.route -> SpendWiseRoute.Settings.title
    SpendWiseRoute.About.route -> SpendWiseRoute.About.title
    else -> "SpendWise"
}
