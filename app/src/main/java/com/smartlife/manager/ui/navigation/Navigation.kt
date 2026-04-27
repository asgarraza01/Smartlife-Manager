// ============================================================
// NAVIGATION
// Location: ui/navigation/Navigation.kt
// Defines all routes and the NavHost composable.
// ============================================================
package com.smartlife.manager.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.smartlife.manager.ui.screens.auth.LoginScreen
import com.smartlife.manager.ui.screens.auth.SignUpScreen
import com.smartlife.manager.ui.screens.dashboard.DashboardScreen
import com.smartlife.manager.ui.screens.habit.HabitScreen
import com.smartlife.manager.ui.screens.notes.NoteDetailScreen
import com.smartlife.manager.ui.screens.notes.NotesScreen
import com.smartlife.manager.ui.screens.settings.SettingsScreen
import com.smartlife.manager.ui.screens.task.AddEditTaskScreen
import com.smartlife.manager.ui.screens.task.TaskScreen

// ─── Route Constants ─────────────────────────────────────
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Dashboard : Screen("dashboard")
    object Tasks : Screen("tasks")
    object AddEditTask : Screen("add_edit_task?taskId={taskId}") {
        fun createRoute(taskId: Long = -1L) = "add_edit_task?taskId=$taskId"
    }
    object Habits : Screen("habits")
    object Notes : Screen("notes")
    object NoteDetail : Screen("note_detail?noteId={noteId}") {
        fun createRoute(noteId: Long = -1L) = "note_detail?noteId=$noteId"
    }
    object Settings : Screen("settings")
}

// ─── Shared animation spec ───────────────────────────────
private val enterTransition: AnimatedContentTransitionScope<*>.() -> EnterTransition = {
    slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(300)
    ) + fadeIn(animationSpec = tween(300))
}

private val exitTransition: AnimatedContentTransitionScope<*>.() -> ExitTransition = {
    slideOutHorizontally(
        targetOffsetX = { -it / 3 },
        animationSpec = tween(300)
    ) + fadeOut(animationSpec = tween(300))
}

private val popEnterTransition: AnimatedContentTransitionScope<*>.() -> EnterTransition = {
    slideInHorizontally(
        initialOffsetX = { -it / 3 },
        animationSpec = tween(300)
    ) + fadeIn(animationSpec = tween(300))
}

private val popExitTransition: AnimatedContentTransitionScope<*>.() -> ExitTransition = {
    slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(300)
    ) + fadeOut(animationSpec = tween(300))
}

// ─── NavHost ─────────────────────────────────────────────
@Composable
fun SmartLifeNavHost(
    navController: NavHostController,
    startDestination: String,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth screens
        composable(
            route = Screen.Login.route,
            enterTransition = { fadeIn(tween(400)) },
            exitTransition = { fadeOut(tween(400)) }
        ) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        composable(
            route = Screen.SignUp.route,
            enterTransition = { enterTransition(this) },
            exitTransition = { exitTransition(this) },
            popEnterTransition = { popEnterTransition(this) },
            popExitTransition = { popExitTransition(this) }
        ) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Main screens
        composable(
            route = Screen.Dashboard.route,
            enterTransition = { fadeIn(tween(400)) },
            exitTransition = { fadeOut(tween(200)) }
        ) {
            DashboardScreen(
                onNavigateToTasks = { navController.navigate(Screen.Tasks.route) },
                onNavigateToHabits = { navController.navigate(Screen.Habits.route) },
                onNavigateToNotes = { navController.navigate(Screen.Notes.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(
            route = Screen.Tasks.route,
            enterTransition = { enterTransition(this) },
            exitTransition = { exitTransition(this) },
            popEnterTransition = { popEnterTransition(this) },
            popExitTransition = { popExitTransition(this) }
        ) {
            TaskScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddTask = { navController.navigate(Screen.AddEditTask.createRoute()) },
                onEditTask = { taskId -> navController.navigate(Screen.AddEditTask.createRoute(taskId)) }
            )
        }

        composable(
            route = Screen.AddEditTask.route,
            arguments = listOf(navArgument("taskId") {
                type = NavType.LongType; defaultValue = -1L
            }),
            enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(350)) + fadeIn(tween(350)) },
            exitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut(tween(300)) },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut(tween(300)) }
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            AddEditTaskScreen(
                taskId = taskId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Habits.route,
            enterTransition = { enterTransition(this) },
            exitTransition = { exitTransition(this) },
            popEnterTransition = { popEnterTransition(this) },
            popExitTransition = { popExitTransition(this) }
        ) {
            HabitScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Notes.route,
            enterTransition = { enterTransition(this) },
            exitTransition = { exitTransition(this) },
            popEnterTransition = { popEnterTransition(this) },
            popExitTransition = { popExitTransition(this) }
        ) {
            NotesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNoteClick = { noteId -> navController.navigate(Screen.NoteDetail.createRoute(noteId)) },
                onAddNote = { navController.navigate(Screen.NoteDetail.createRoute()) }
            )
        }

        composable(
            route = Screen.NoteDetail.route,
            arguments = listOf(navArgument("noteId") {
                type = NavType.LongType; defaultValue = -1L
            }),
            enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(350)) + fadeIn(tween(350)) },
            exitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut(tween(300)) },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut(tween(300)) }
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
            NoteDetailScreen(
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Settings.route,
            enterTransition = { enterTransition(this) },
            exitTransition = { exitTransition(this) },
            popEnterTransition = { popEnterTransition(this) },
            popExitTransition = { popExitTransition(this) }
        ) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode
            )
        }
    }
}
