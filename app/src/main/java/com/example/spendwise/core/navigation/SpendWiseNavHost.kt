package com.example.spendwise.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendwise.core.designsystem.component.SpendWiseBottomBar
import com.example.spendwise.core.designsystem.component.SpendWiseNavigationDrawer
import com.example.spendwise.core.designsystem.component.SpendWiseTopBar
import com.example.spendwise.feature.accounts.AccountsScreen
import com.example.spendwise.feature.addtransaction.AddTransactionScreen
import com.example.spendwise.feature.budgets.BudgetsScreen
import com.example.spendwise.feature.categories.CategoriesScreen
import com.example.spendwise.feature.dashboard.DashboardScreen
import com.example.spendwise.feature.recurring.RecurringScreen
import com.example.spendwise.feature.reports.ReportsScreen
import com.example.spendwise.feature.settings.AboutScreen
import com.example.spendwise.feature.settings.SettingsScreen
import com.example.spendwise.feature.transactiondetail.TransactionDetailScreen
import com.example.spendwise.feature.transactions.TransactionsScreen
import kotlinx.coroutines.launch

@Composable
fun SpendWiseRoot() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val canNavigateBack = currentRoute !in topLevelRoutes
    val showBottomBar = currentRoute in bottomNavigationItems.map { it.route }
    val showAddTransactionFab = currentRoute == SpendWiseRoute.Dashboard.route ||
        currentRoute == SpendWiseRoute.Transactions.route

    SpendWiseNavigationDrawer(
        drawerState = drawerState,
        items = drawerNavigationItems,
        currentRoute = currentRoute,
        onItemClick = { route ->
            navController.navigateToTopLevelDestination(route)
            scope.launch { drawerState.close() }
        },
    ) {
        Scaffold(
            topBar = {
                SpendWiseTopBar(
                    title = titleForRoute(currentRoute),
                    canNavigateBack = canNavigateBack,
                    onNavigationClick = {
                        if (canNavigateBack) {
                            navController.navigateUp()
                        } else {
                            scope.launch { drawerState.open() }
                        }
                    },
                )
            },
            bottomBar = {
                if (showBottomBar) {
                    SpendWiseBottomBar(
                        items = bottomNavigationItems,
                        currentRoute = currentRoute,
                        onItemClick = navController::navigateToTopLevelDestination,
                    )
                }
            },
            floatingActionButton = {
                if (showAddTransactionFab) {
                    FloatingActionButton(
                        onClick = { navController.navigate(SpendWiseRoute.AddTransaction.route) },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add transaction",
                        )
                    }
                }
            },
        ) { innerPadding ->
            SpendWiseNavGraph(
                navController = navController,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun SpendWiseNavGraph(
    navController: NavHostController,
    contentPadding: PaddingValues,
) {
    NavHost(
        navController = navController,
        startDestination = SpendWiseRoute.Dashboard.route,
        modifier = Modifier.padding(contentPadding),
    ) {
        composable(SpendWiseRoute.Dashboard.route) {
            DashboardScreen()
        }
        composable(SpendWiseRoute.Transactions.route) {
            TransactionsScreen(
                onOpenTransaction = { transactionId ->
                    navController.navigate(SpendWiseRoute.TransactionDetail.createRoute(transactionId))
                },
            )
        }
        composable(SpendWiseRoute.AddTransaction.route) {
            AddTransactionScreen(onNavigateBack = navController::navigateUp)
        }
        composable(
            route = SpendWiseRoute.TransactionDetail.route,
            arguments = listOf(
                navArgument(SpendWiseRoute.TransactionDetail.ARG_TRANSACTION_ID) {
                    type = NavType.StringType
                },
            ),
        ) { backStackEntry ->
            TransactionDetailScreen(
                transactionId = backStackEntry.arguments
                    ?.getString(SpendWiseRoute.TransactionDetail.ARG_TRANSACTION_ID)
                    .orEmpty(),
                onNavigateBack = navController::navigateUp,
            )
        }
        composable(SpendWiseRoute.Budgets.route) {
            BudgetsScreen()
        }
        composable(SpendWiseRoute.Categories.route) {
            CategoriesScreen()
        }
        composable(SpendWiseRoute.Accounts.route) {
            AccountsScreen()
        }
        composable(SpendWiseRoute.Reports.route) {
            ReportsScreen()
        }
        composable(SpendWiseRoute.Recurring.route) {
            RecurringScreen()
        }
        composable(SpendWiseRoute.Settings.route) {
            SettingsScreen()
        }
        composable(SpendWiseRoute.About.route) {
            AboutScreen()
        }
    }
}

private fun NavHostController.navigateToTopLevelDestination(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
