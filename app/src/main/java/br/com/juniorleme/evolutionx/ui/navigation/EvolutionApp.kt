package br.com.juniorleme.evolutionx.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavItem
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavigationBar
import br.com.juniorleme.evolutionx.ui.components.EvolutionScaffold
import br.com.juniorleme.evolutionx.ui.goals.GoalFormScreen
import br.com.juniorleme.evolutionx.ui.goals.GoalsScreen
import br.com.juniorleme.evolutionx.ui.goals.NewGoalTypeScreen
import br.com.juniorleme.evolutionx.ui.history.HistoryContent
import br.com.juniorleme.evolutionx.ui.history.SessionDetailScreen
import br.com.juniorleme.evolutionx.ui.library.ExerciseDetailScreen
import br.com.juniorleme.evolutionx.ui.library.ExerciseFormScreen
import br.com.juniorleme.evolutionx.ui.library.LibraryScreen
import br.com.juniorleme.evolutionx.ui.program.ExercisePickerScreen
import br.com.juniorleme.evolutionx.ui.program.NewProgramScreen
import br.com.juniorleme.evolutionx.ui.program.ProgramEditorScreen
import br.com.juniorleme.evolutionx.ui.program.ProgramsContent
import br.com.juniorleme.evolutionx.ui.program.RoutineEditorScreen
import br.com.juniorleme.evolutionx.ui.block.BlockCloseScreen
import br.com.juniorleme.evolutionx.ui.block.BlockHistoryScreen
import br.com.juniorleme.evolutionx.ui.block.BlockSnapshotScreen
import br.com.juniorleme.evolutionx.ui.program.BlockDetailScreen
import br.com.juniorleme.evolutionx.ui.progress.ProgressScreen
import br.com.juniorleme.evolutionx.ui.progress.RecordsScreen
import br.com.juniorleme.evolutionx.ui.settings.AndroidBackupScreen
import br.com.juniorleme.evolutionx.ui.settings.SettingsScreen
import br.com.juniorleme.evolutionx.ui.today.TodayScreen
import br.com.juniorleme.evolutionx.ui.workout.ExecutionScreen
import br.com.juniorleme.evolutionx.ui.workout.SessionExercisePickerScreen
import br.com.juniorleme.evolutionx.ui.workout.SummaryScreen

/** Raiz da interface: barra inferior com estado por aba e rota de Configurações. */
@Composable
fun EvolutionApp(openExport: Boolean = false, onOpenExportHandled: () -> Unit = {}) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    LaunchedEffect(openExport) {
        if (openExport) {
            navController.navigate(Routes.SETTINGS_EXPORT) { launchSingleTop = true }
            onOpenExportHandled()
        }
    }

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
                TodayScreen(
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onCreateProgram = { navController.navigate(Routes.PROGRAM_NEW) },
                    onOpenSession = { navController.navigate(Routes.execution(it)) },
                    onOpenBlock = { id, ready ->
                        navController.navigate(if (ready) Routes.blockClose(id) else Routes.block(id))
                    },
                )
            }
            composable(TopLevelDestination.PROGRESS.route) {
                ProgressScreen(
                    onOpenRecords = { navController.navigate(Routes.RECORDS) },
                    onOpenSession = { navController.navigate(Routes.sessionDetail(it)) },
                    onGoToday = {
                        navController.navigate(TopLevelDestination.TODAY.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(
                route = Routes.BLOCK,
                arguments = listOf(navArgument("programId") { type = NavType.LongType }),
            ) { entry ->
                BlockDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onCloseBlock = { navController.navigate(Routes.blockClose(it)) },
                    onOpenHistory = { navController.navigate(Routes.BLOCK_HISTORY) },
                )
            }
            composable(
                route = Routes.BLOCK_CLOSE,
                arguments = listOf(navArgument("programId") { type = NavType.LongType }),
            ) {
                BlockCloseScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onAccepted = { navController.popBackStack(TopLevelDestination.TODAY.route, inclusive = false) },
                )
            }
            composable(Routes.BLOCK_HISTORY) {
                BlockHistoryScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onOpenSnapshot = { navController.navigate(Routes.blockSnapshot(it)) },
                )
            }
            composable(
                route = Routes.BLOCK_SNAPSHOT,
                arguments = listOf(navArgument("snapshotId") { type = NavType.LongType }),
            ) { BlockSnapshotScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(Routes.RECORDS) { RecordsScreen(onNavigateBack = { navController.popBackStack() }) }
            composable(TopLevelDestination.GOALS.route) { GoalsScreen(onNewGoal = { navController.navigate(Routes.GOAL_TYPE) }) }
            composable(Routes.GOAL_TYPE) {
                NewGoalTypeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onPick = { navController.navigate(Routes.goalForm(it.name)) },
                )
            }
            composable(
                route = Routes.GOAL_FORM,
                arguments = listOf(navArgument("type") { type = NavType.StringType }),
            ) {
                GoalFormScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack(TopLevelDestination.GOALS.route, inclusive = false) },
                )
            }
            composable(TopLevelDestination.LIBRARY.route) {
                LibraryScreen(
                    onOpenExercise = { navController.navigate(Routes.exerciseDetail(it)) },
                    onCreateExercise = { navController.navigate(Routes.EXERCISE_NEW) },
                    historyContent = {
                        HistoryContent(
                            onOpenSession = { navController.navigate(Routes.sessionDetail(it)) },
                            onGoToday = {
                                navController.navigate(TopLevelDestination.TODAY.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    },
                    programsContent = {
                        ProgramsContent(
                            onOpenProgram = { navController.navigate(Routes.program(it)) },
                            onNewProgram = { navController.navigate(Routes.PROGRAM_NEW) },
                        )
                    },
                )
            }
            composable(
                route = Routes.EXECUTION,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
            ) { entry ->
                val sessionId = entry.arguments?.getLong("sessionId") ?: 0L
                ExecutionScreen(
                    sessionId = sessionId,
                    onLeave = { navController.popBackStack() },
                    onAddExercise = { navController.navigate(Routes.sessionPick(it)) },
                    onFinished = { id ->
                        navController.navigate(Routes.summary(id)) {
                            popUpTo(TopLevelDestination.TODAY.route)
                        }
                    },
                )
            }
            composable(
                route = Routes.SESSION_PICK,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
            ) {
                SessionExercisePickerScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.SUMMARY,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
            ) {
                SummaryScreen(onBackToToday = { navController.popBackStack(TopLevelDestination.TODAY.route, inclusive = false) })
            }
            composable(
                route = Routes.SESSION_DETAIL,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
            ) {
                SessionDetailScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.PROGRAM_NEW) {
                NewProgramScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onCreated = { id ->
                        navController.navigate(Routes.program(id)) {
                            popUpTo(Routes.PROGRAM_NEW) { inclusive = true }
                        }
                    },
                )
            }
            composable(
                route = Routes.PROGRAM,
                arguments = listOf(navArgument("programId") { type = NavType.LongType }),
            ) {
                ProgramEditorScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onOpenRoutine = { navController.navigate(Routes.routine(it)) },
                )
            }
            composable(
                route = Routes.ROUTINE,
                arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
            ) {
                RoutineEditorScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onAddExercise = { navController.navigate(Routes.routinePick(it)) },
                )
            }
            composable(
                route = Routes.ROUTINE_PICK,
                arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
            ) {
                ExercisePickerScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.EXERCISE_NEW) {
                ExerciseFormScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.EXERCISE_DETAIL,
                arguments = listOf(navArgument("exerciseId") { type = NavType.StringType }),
            ) {
                ExerciseDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.exerciseEdit(it)) },
                    // A tela de evolução por exercício chega com o ticket 09.
                    onViewHistory = {
                        navController.navigate(TopLevelDestination.PROGRESS.route) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(
                route = Routes.EXERCISE_EDIT,
                arguments = listOf(navArgument("exerciseId") { type = NavType.StringType }),
            ) {
                ExerciseFormScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.SETTINGS_PATTERN,
                arguments = listOf(navArgument("exportNow") { type = NavType.BoolType; defaultValue = false }),
            ) { entry ->
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onOpenAndroidBackup = { navController.navigate(Routes.ANDROID_BACKUP) },
                    autoExport = entry.arguments?.getBoolean("exportNow") ?: false,
                )
            }
            composable(Routes.ANDROID_BACKUP) {
                AndroidBackupScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
