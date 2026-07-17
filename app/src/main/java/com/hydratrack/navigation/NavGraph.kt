package com.hydratrack.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hydratrack.ui.screens.AchievementsScreen
import com.hydratrack.ui.screens.AddWaterScreen
import com.hydratrack.ui.screens.ChallengesScreen
import com.hydratrack.ui.screens.GroupFeedScreen
import com.hydratrack.ui.screens.GroupsScreen
import com.hydratrack.ui.screens.HomeScreen
import com.hydratrack.ui.screens.LoginScreen
import com.hydratrack.ui.screens.ProfileScreen
import com.hydratrack.ui.screens.RankingScreen
import com.hydratrack.ui.screens.RegisterScreen
import com.hydratrack.ui.screens.SplashScreen
import com.hydratrack.ui.screens.StatisticsScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "splash",
    ) {
        composable("splash") {
            SplashScreen(navController = navController)
        }
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("register") {
            RegisterScreen(navController = navController)
        }
        composable("home") {
            HomeScreen(navController = navController)
        }
        composable("add_water") {
            AddWaterScreen(navController = navController)
        }
        composable(
            route = "ranking?groupId={groupId}",
            arguments = listOf(
                navArgument("groupId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: -1
            RankingScreen(
                navController = navController,
                groupId = if (groupId > 0) groupId else null,
            )
        }
        composable("groups") {
            GroupsScreen(navController = navController)
        }
        composable(
            route = "group_feed/{groupId}",
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            GroupFeedScreen(navController = navController, groupId = groupId)
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }
        composable("stats") {
            StatisticsScreen(navController = navController)
        }
        composable("achievements") {
            AchievementsScreen(navController = navController)
        }
        composable("challenges") {
            ChallengesScreen(navController = navController)
        }
    }
}
