package com.example

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.ui.components.AddCategoryDialog
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.BudgetDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.viewmodel.ExpenseTrackerUiState
import com.example.ui.viewmodel.ExpenseTrackerViewModel
import kotlinx.coroutines.launch

object Routes {
    const val OVERVIEW = "overview"
    const val TRANSACTIONS = "transactions"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
}

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    NavDestinationItem(
        route = Routes.OVERVIEW,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_overview"
    ),
    NavDestinationItem(
        route = Routes.TRANSACTIONS,
        labelRes = R.string.nav_transactions,
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_transactions"
    ),
    NavDestinationItem(
        route = Routes.ANALYTICS,
        labelRes = R.string.nav_analytics,
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_analytics"
    ),
    NavDestinationItem(
        route = Routes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun TakaTrackApp(
    uiState: ExpenseTrackerUiState,
    viewModel: ExpenseTrackerViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showTransactionSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var addCategoryInitialType by remember { mutableStateOf<TransactionType?>(null) }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openNewTransaction: () -> Unit = {
        editingTransaction = null
        showTransactionSheet = true
    }

    val openEditTransaction: (TransactionEntity) -> Unit = { entity ->
        editingTransaction = entity
        showTransactionSheet = true
    }

    val deleteWithUndo: (TransactionEntity) -> Unit = { entity ->
        viewModel.deleteTransaction(entity.id)
        coroutineScope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "Deleted \"${entity.title}\"",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreTransaction(entity)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                val isSettings = currentDestination?.route == Routes.SETTINGS
                if (!isSettings) {
                    FloatingActionButton(
                        onClick = openNewTransaction,
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_transaction")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_transaction)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        topDestinations.forEach { dest ->
                            val selected =
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        topDestinations.forEach { dest ->
                            val selected =
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.OVERVIEW,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.OVERVIEW) {
                        OverviewScreen(
                            uiState = uiState,
                            onPreviousMonth = viewModel::selectPreviousMonth,
                            onNextMonth = viewModel::selectNextMonth,
                            onResetToCurrentMonth = viewModel::selectCurrentMonth,
                            onToggleQuickDarkMode = viewModel::cycleQuickDarkMode,
                            onEditBudgetClick = { showBudgetDialog = true },
                            onAddTransactionClick = openNewTransaction,
                            onEditTransactionClick = openEditTransaction,
                            onDeleteTransactionClick = deleteWithUndo,
                            onViewAllHistory = { navigateToTab(Routes.TRANSACTIONS) },
                            onViewAnalytics = { navigateToTab(Routes.ANALYTICS) }
                        )
                    }

                    composable(Routes.TRANSACTIONS) {
                        TransactionsScreen(
                            uiState = uiState,
                            onPreviousMonth = viewModel::selectPreviousMonth,
                            onNextMonth = viewModel::selectNextMonth,
                            onResetToCurrentMonth = viewModel::selectCurrentMonth,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onTypeFilterChange = viewModel::setTypeFilter,
                            onCategoryFilterChange = viewModel::setCategoryFilter,
                            onAddTransactionClick = openNewTransaction,
                            onEditTransactionClick = openEditTransaction,
                            onDeleteTransactionClick = deleteWithUndo
                        )
                    }

                    composable(Routes.ANALYTICS) {
                        AnalyticsScreen(
                            uiState = uiState,
                            onPreviousMonth = viewModel::selectPreviousMonth,
                            onNextMonth = viewModel::selectNextMonth,
                            onResetToCurrentMonth = viewModel::selectCurrentMonth,
                            onAddTransactionClick = openNewTransaction
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onSelectCurrency = viewModel::setCurrency,
                            onEditBudgetClick = { showBudgetDialog = true },
                            onAddCategoryClick = { type -> addCategoryInitialType = type },
                            onDeleteCustomCategory = viewModel::deleteCustomCategory,
                            onClearAllTransactions = {
                                viewModel.clearAllTransactions()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("All transactions cleared")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        AddEditTransactionSheet(
            editingTransaction = editingTransaction,
            categories = uiState.categories,
            currency = uiState.settings.currency,
            onDismiss = { showTransactionSheet = false },
            onSave = { existingId, existingCreatedAt, title, amount, type, categoryId, dateMillis, method ->
                viewModel.saveTransaction(
                    existingId = existingId,
                    existingCreatedAt = existingCreatedAt,
                    title = title,
                    amount = amount,
                    type = type,
                    categoryId = categoryId,
                    dateMillis = dateMillis,
                    paymentMethod = method
                )
                showTransactionSheet = false
            },
            onDelete = { id ->
                val toDelete = editingTransaction
                showTransactionSheet = false
                if (toDelete != null && toDelete.id == id) {
                    deleteWithUndo(toDelete)
                } else {
                    viewModel.deleteTransaction(id)
                }
            },
            onRequestAddCategory = { type ->
                addCategoryInitialType = type
            }
        )
    }

    if (showBudgetDialog) {
        BudgetDialog(
            currentBudget = uiState.settings.monthlyBudget,
            currency = uiState.settings.currency,
            onDismiss = { showBudgetDialog = false },
            onSaveBudget = { newBudget ->
                viewModel.setMonthlyBudget(newBudget)
                showBudgetDialog = false
            }
        )
    }

    val pendingCatType = addCategoryInitialType
    if (pendingCatType != null) {
        AddCategoryDialog(
            initialType = pendingCatType,
            onDismiss = { addCategoryInitialType = null },
            onConfirm = { name, type, iconKey, colorHex ->
                viewModel.addCustomCategory(name, type, iconKey, colorHex)
                addCategoryInitialType = null
            }
        )
    }
}
