package br.com.juniorleme.evolutionx.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavItem
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavigationBar
import br.com.juniorleme.evolutionx.ui.components.EvolutionScaffold
import br.com.juniorleme.evolutionx.ui.goals.GoalsScreen
import br.com.juniorleme.evolutionx.ui.library.LibraryScreen
import br.com.juniorleme.evolutionx.ui.progress.ProgressScreen
import br.com.juniorleme.evolutionx.ui.settings.SettingsScreen
import br.com.juniorleme.evolutionx.ui.today.TodayScreen

/** Raiz da interface: barra inferior com estado por aba e rota de Configurações. */
@Composable
fun EvolutionApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    val navItems = TopLevelDestination.entries.map { destination ->
        EvolutionNavItem(
            route = destination.route,
            label = stringResource(destination.labelRes),
            icon = destination.icon,
        )
    }

    EvolutionScaffold(
        bottomBar = {
            if (showBottomBar) {
                EvolutionNavigationBar(
                    items = navItems,
                    currentRoute = currentRoute,
                    onSelect = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.TODAY.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.TODAY.route) {
                TodayScreen(onOpenSettings = { navController.navigate(Routes.SETTINGS) })
            }
            composable(TopLevelDestination.PROGRESS.route) { ProgressScreen() }
            composable(TopLevelDestination.GOALS.route) { GoalsScreen() }
            composable(TopLevelDestination.LIBRARY.route) { LibraryScreen() }
            composable(Routes.SETTINGS) {
                SettingsScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
