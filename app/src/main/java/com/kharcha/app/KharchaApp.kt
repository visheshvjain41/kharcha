package com.kharcha.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.kharcha.app.ui.demo.SampleData
import com.kharcha.app.ui.demo.AppTotal
import com.kharcha.app.ui.demo.BottomTab
import com.kharcha.app.ui.demo.CategoryTotal
import com.kharcha.app.ui.demo.Expense
import com.kharcha.app.ui.demo.ExpenseCategory
import com.kharcha.app.ui.demo.LedgerDayGroup
import com.kharcha.app.ui.demo.MerchantTotal
import com.kharcha.app.ui.screens.AddEditExpenseScreen
import com.kharcha.app.ui.screens.CoachScreen
import com.kharcha.app.ui.screens.HomeScreen
import com.kharcha.app.ui.screens.LedgerScreen
import com.kharcha.app.ui.screens.MonthlyStatementScreen
import com.kharcha.app.ui.screens.OnboardingScreen
import com.kharcha.app.ui.screens.SettingsScreen
import com.kharcha.app.ui.screens.SplitsScreen
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaCardElevated
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

private sealed interface KharchaRoute {
    data class Tab(val tab: BottomTab) : KharchaRoute
    data class AddEditExpense(val expense: Expense?) : KharchaRoute
    data object MonthlyStatement : KharchaRoute
    data object Settings : KharchaRoute
    data object Onboarding : KharchaRoute
}

@Composable
fun KharchaApp(
    startInOnboarding: Boolean = false,
    onOpenReader: (() -> Unit)? = null,
    readerActive: Boolean = false
) {
    var route by remember {
        mutableStateOf<KharchaRoute>(
            if (startInOnboarding) KharchaRoute.Onboarding else KharchaRoute.Tab(BottomTab.HOME)
        )
    }
    var lastTab by remember { mutableStateOf(BottomTab.HOME) }
    val store = OrderStore.get(LocalContext.current)
    val rows by store.rows.collectAsState()
    var demoExpenses by remember { mutableStateOf(SampleData.initialExpenses) }
    val expenses = rows.map { it.toExpense() } + demoExpenses
    var budgetConfig by remember { mutableStateOf(SampleData.initialBudgetConfig) }
    var permissions by remember { mutableStateOf(SampleData.initialPermissions) }

    val activeSpending = remember(expenses) {
        expenses.filter { !it.notSpending && !it.fixedCost }
    }
    val spentToday = remember(activeSpending) {
        activeSpending.filter { it.dayLabel == "Today" }.sumOf { it.amount }
    }
    val spentThisMonth = remember(activeSpending) {
        activeSpending.sumOf { it.amount }
    }
    val uncategorizedCount = remember(activeSpending) {
        activeSpending.count { it.category == null }
    }
    val categoryTotals = remember(activeSpending) {
        ExpenseCategory.entries.map { category ->
            CategoryTotal(
                category = category,
                amount = activeSpending.filter { it.category == category }.sumOf { it.amount }
            )
        }
    }
    val dayGroups = remember(expenses) {
        expenses
            .groupBy { it.dayLabel }
            .values
            .map { items ->
                LedgerDayGroup(
                    dayLabel = items.first().dayLabel,
                    dayOrder = items.minOf { it.dayOrder },
                    totalAmount = items.filter { !it.notSpending }.sumOf { it.amount },
                    expenses = items
                )
            }
            .sortedBy { it.dayOrder }
    }
    val appTotals = remember(activeSpending) {
        activeSpending
            .groupBy { it.appName }
            .map { (appName, items) ->
                AppTotal(
                    appName = appName,
                    amount = items.sumOf { it.amount },
                    transactionCount = items.size
                )
            }
            .sortedByDescending { it.amount }
    }
    val topMerchants = remember(activeSpending) {
        activeSpending
            .groupBy { it.merchant }
            .map { (merchant, items) ->
                MerchantTotal(
                    merchant = merchant,
                    amount = items.sumOf { it.amount },
                    transactionCount = items.size
                )
            }
            .sortedByDescending { it.amount }
            .take(5)
    }

    val currentTab = (route as? KharchaRoute.Tab)?.tab

    androidx.activity.compose.BackHandler(enabled = route !is KharchaRoute.Tab || currentTab != BottomTab.HOME) {
        route = when (route) {
            is KharchaRoute.AddEditExpense -> KharchaRoute.Tab(lastTab)
            KharchaRoute.MonthlyStatement -> KharchaRoute.Tab(BottomTab.LEDGER)
            else -> KharchaRoute.Tab(BottomTab.HOME)
        }
    }

    Scaffold(
        containerColor = KharchaBackground,
        topBar = {
            androidx.compose.foundation.layout.Column {
                Text("Demo data · changes last for this session", modifier = Modifier.padding(8.dp), color = KharchaTextSecondary)
                if (currentTab == BottomTab.HOME && onOpenReader != null) {
                    Text(if (readerActive) "Automatic reading is on" else "Automatic reading is off", modifier = Modifier.padding(horizontal = 8.dp), color = KharchaTextSecondary)
                    androidx.compose.material3.Button(onClick = onOpenReader, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(if (readerActive) "View recent screens" else "Open reader setup")
                    }
                }
            }
        },
        bottomBar = {
            if (currentTab != null) {
                NavigationBar(containerColor = KharchaCard) {
                    BottomTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                lastTab = tab
                                route = KharchaRoute.Tab(tab)
                            },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab),
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = KharchaAccent,
                                selectedTextColor = KharchaAccent,
                                unselectedIconColor = KharchaTextSecondary,
                                unselectedTextColor = KharchaTextSecondary,
                                indicatorColor = KharchaCardElevated
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (val active = route) {
            is KharchaRoute.Tab -> when (active.tab) {
                BottomTab.HOME -> HomeScreen(
                    spentToday = spentToday,
                    dailyLimit = budgetConfig.dailyLimit,
                    spentThisMonth = spentThisMonth,
                    monthlyBudget = budgetConfig.monthlyBudget,
                    categoryTotals = categoryTotals,
                    uncategorizedCount = uncategorizedCount,
                    onOpenSettings = { route = KharchaRoute.Settings },
                    onUncategorizedClick = {
                        val firstUncategorized = expenses.firstOrNull { it.category == null }
                        if (firstUncategorized != null) {
                            route = KharchaRoute.AddEditExpense(firstUncategorized)
                        } else {
                            lastTab = BottomTab.LEDGER
                            route = KharchaRoute.Tab(BottomTab.LEDGER)
                        }
                    },
                    modifier = contentModifier
                )

                BottomTab.LEDGER -> LedgerScreen(
                    dayGroups = dayGroups,
                    onAddExpense = { route = KharchaRoute.AddEditExpense(null) },
                    onEditExpense = { expense -> route = KharchaRoute.AddEditExpense(expense) },
                    onOpenMonthlyStatement = { route = KharchaRoute.MonthlyStatement },
                    modifier = contentModifier
                )

                BottomTab.SPLITS -> SplitsScreen(modifier = contentModifier)
                BottomTab.COACH -> CoachScreen(modifier = contentModifier)
            }

            is KharchaRoute.AddEditExpense -> AddEditExpenseScreen(
                existingExpense = active.expense,
                onSave = { saved ->
                    if (saved.id.startsWith("zomato:")) store.edit(saved)
                    else demoExpenses = if (demoExpenses.any { it.id == saved.id }) {
                        demoExpenses.map { if (it.id == saved.id) saved else it }
                    } else {
                        listOf(saved) + demoExpenses
                    }
                    lastTab = BottomTab.LEDGER
                    route = KharchaRoute.Tab(BottomTab.LEDGER)
                },
                onBack = { route = KharchaRoute.Tab(lastTab) },
                modifier = contentModifier
            )

            KharchaRoute.MonthlyStatement -> MonthlyStatementScreen(
                monthLabel = "December",
                totalSpent = spentThisMonth,
                categoryTotals = categoryTotals,
                appTotals = appTotals,
                topMerchants = topMerchants,
                onExportCsv = {},
                onBack = { route = KharchaRoute.Tab(BottomTab.LEDGER) },
                modifier = contentModifier
            )

            KharchaRoute.Settings -> SettingsScreen(
                budgetConfig = budgetConfig,
                permissions = permissions,
                onSaveBudget = { updated ->
                    budgetConfig = updated
                    route = KharchaRoute.Tab(BottomTab.HOME)
                },
                onUpdatePermissions = { permissions = it },
                onOpenOnboarding = { route = KharchaRoute.Onboarding },
                onDeleteAllData = {
                    store.clear()
                    demoExpenses = emptyList()
                    route = KharchaRoute.Tab(BottomTab.HOME)
                },
                onBack = { route = KharchaRoute.Tab(BottomTab.HOME) },
                modifier = contentModifier
            )

            KharchaRoute.Onboarding -> OnboardingScreen(
                initialConfig = budgetConfig,
                initialPermissions = permissions,
                consentCopy = SampleData.CONSENT_COPY,
                onComplete = { updatedConfig, updatedPermissions ->
                    budgetConfig = updatedConfig
                    permissions = updatedPermissions
                    route = KharchaRoute.Tab(BottomTab.HOME)
                },
                onClose = { route = KharchaRoute.Tab(BottomTab.HOME) },
                modifier = contentModifier
            )
        }
    }
}

private fun tabIcon(tab: BottomTab): ImageVector = when (tab) {
    BottomTab.HOME -> Icons.Rounded.Home
    BottomTab.LEDGER -> Icons.Rounded.List
    BottomTab.SPLITS -> Icons.Rounded.Person
    BottomTab.COACH -> Icons.Rounded.Star
}
