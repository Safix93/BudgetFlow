package com.budgetflow.app.ui

import com.budgetflow.app.i18n.tr
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.budgetflow.app.ui.screens.AddExpenseScreen
import com.budgetflow.app.ui.screens.GoalDetailScreen
import com.budgetflow.app.ui.screens.GoalEditorScreen
import com.budgetflow.app.ui.screens.GoalsScreen
import com.budgetflow.app.ui.screens.HistoryScreen
import com.budgetflow.app.ui.screens.HomeScreen
import com.budgetflow.app.ui.screens.SettingsScreen
import com.budgetflow.app.ui.screens.StatsScreen
import kotlinx.coroutines.launch

private enum class Tab(val route: String, private val fr: String, private val en: String, val icon: ImageVector) {
    HOME("home", "Accueil", "Home", Icons.Outlined.Home),
    HISTORY("history", "Historique", "History", Icons.AutoMirrored.Outlined.List),
    STATS("stats", "Stats", "Stats", Icons.Outlined.PieChart),
    GOALS("goals", "Objectifs", "Goals", Icons.Outlined.Savings),
    SETTINGS("settings", "Réglages", "Settings", Icons.Outlined.Settings);

    val label: String get() = tr(fr, en)
}

private const val ADD = "add"
private const val EDIT = "edit/{id}"
private const val GOAL = "goal/{id}"
private const val GOAL_EDIT = "goal-edit/{id}" // id = 0 : nouvel objectif

@Composable
fun BudgetFlowRoot(vm: MainViewModel) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    // Tablette / paysage large : rail latéral + contenu sur 2 colonnes
    val isWide = LocalConfiguration.current.screenWidthDp >= 600
    val columns = if (isWide) 2 else 1
    val showChrome = route == null || Tab.entries.any { it.route == route }

    fun go(tab: Tab) = nav.navigateTab(tab.route)

    Row(Modifier.fillMaxSize()) {
        if (isWide && showChrome) {
            NavigationRail(
                header = {
                    ExtendedFloatingActionButton(
                        onClick = { nav.navigate(ADD) },
                        icon = { Icon(Icons.Filled.Add, null) },
                        text = { Text(tr("Dépense", "Expense")) },
                    )
                },
            ) {
                Tab.entries.forEach { tab ->
                    NavigationRailItem(
                        selected = route == tab.route,
                        onClick = { go(tab) },
                        icon = { Icon(tab.icon, null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            snackbarHost = { SnackbarHost(snackbar) },
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                // « + Dépense » sur l'accueil et l'historique, « + Objectif » sur les objectifs
                val fab = when (route) {
                    Tab.HOME.route, Tab.HISTORY.route -> if (isWide) null else tr("Dépense", "Expense")
                    Tab.GOALS.route -> tr("Objectif", "Goal")
                    else -> null
                }
                AnimatedVisibility(fab != null, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                    ExtendedFloatingActionButton(
                        onClick = { if (route == Tab.GOALS.route) nav.navigate("goal-edit/0") else nav.navigate(ADD) },
                        icon = { Icon(Icons.Filled.Add, null) },
                        text = { Text(fab ?: "") },
                    )
                }
            },
            bottomBar = {
                Column {
                    AnimatedVisibility(
                        visible = !isWide && showChrome,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                    ) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            Tab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = route == tab.route,
                                    onClick = { go(tab) },
                                    icon = { Icon(tab.icon, null) },
                                    label = { Text(tab.label, maxLines = 1) },
                                )
                            }
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = Tab.HOME.route,
                modifier = Modifier.padding(padding),
                enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 24 } },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) },
            ) {
                composable(Tab.HOME.route) {
                    HomeScreen(vm, columns, onSeeAll = { go(Tab.HISTORY) }, onEdit = { nav.navigate("edit/$it") })
                }
                composable(Tab.HISTORY.route) {
                    HistoryScreen(vm, snackbar, onEdit = { nav.navigate("edit/$it") })
                }
                composable(Tab.STATS.route) {
                    StatsScreen(vm, columns)
                }
                composable(Tab.GOALS.route) {
                    GoalsScreen(
                        vm, columns, snackbar,
                        onOpen = { nav.navigate("goal/$it") },
                        onCreate = { nav.navigate("goal-edit/0") },
                    )
                }
                composable(Tab.SETTINGS.route) {
                    SettingsScreen(vm, snackbar)
                }
                composable(ADD) {
                    AddExpenseScreen(vm, expenseId = null) { saved, _ ->
                        if (saved) scope.launch { snackbar.showSnackbar(tr("Dépense ajoutée ✅", "Expense added ✅")) }
                        nav.popBackStack()
                    }
                }
                composable(EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    AddExpenseScreen(vm, expenseId = id) { saved, _ ->
                        if (saved) scope.launch { snackbar.showSnackbar(tr("Dépense modifiée ✅", "Expense updated ✅")) }
                        nav.popBackStack()
                    }
                }
                composable(GOAL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    GoalDetailScreen(
                        vm, id, snackbar,
                        onBack = { nav.popBackStack() },
                        onEdit = { nav.navigate("goal-edit/$id") },
                    )
                }
                composable(GOAL_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    GoalEditorScreen(vm, goalId = id.takeIf { it != 0L }) { nav.popBackStack() }
                }
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
