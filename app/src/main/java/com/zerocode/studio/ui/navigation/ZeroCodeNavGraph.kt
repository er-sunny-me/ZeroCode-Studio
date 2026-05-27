package com.zerocode.studio.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zerocode.studio.ui.screens.building.BuildingScreen
import com.zerocode.studio.ui.screens.done.DoneScreen
import com.zerocode.studio.ui.screens.home.HomeScreen
import com.zerocode.studio.ui.screens.preview.PreviewScreen
import com.zerocode.studio.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Preview : Screen("preview/{projectId}") {
        fun createRoute(projectId: Long) = "preview/$projectId"
    }
    object Building : Screen("building/{projectId}") {
        fun createRoute(projectId: Long) = "building/$projectId"
    }
    object Done : Screen("done/{buildId}") {
        fun createRoute(buildId: String) = "done/$buildId"
    }
    object Settings : Screen("settings")
}

@Composable
fun ZeroCodeNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(350)
            ) + fadeOut(tween(200))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(350)
            ) + fadeOut(tween(200))
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToPreview = { projectId ->
                    navController.navigate(Screen.Preview.createRoute(projectId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.Preview.route,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
            PreviewScreen(
                projectId = projectId,
                onNavigateToBuilding = { id ->
                    navController.navigate(Screen.Building.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Building.route,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
            BuildingScreen(
                projectId = projectId,
                onBuildComplete = { buildId ->
                    navController.navigate(Screen.Done.createRoute(buildId)) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(
            route = Screen.Done.route,
            arguments = listOf(navArgument("buildId") { type = NavType.StringType })
        ) { backStackEntry ->
            val buildId = backStackEntry.arguments?.getString("buildId") ?: ""
            DoneScreen(
                buildId = buildId,
                onBuildAnother = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
