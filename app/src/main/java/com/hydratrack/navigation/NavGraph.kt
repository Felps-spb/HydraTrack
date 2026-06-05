package com.hydratrack.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hydratrack.ui.screens.ChallengeScreen
import com.hydratrack.ui.screens.CreateGroupScreen
import com.hydratrack.ui.screens.JoinGroupScreen
import com.hydratrack.ui.screens.PhotoProofScreen
import com.hydratrack.ui.screens.ProfileScreen
import com.hydratrack.ui.screens.RankingScreen
import com.hydratrack.ui.screens.StreakScreen
import com.hydratrack.ui.screens.WelcomeScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "welcome",
    ) {
        composable("welcome") {
            WelcomeScreen(navController = navController)
        }
        composable("create_group") {
            CreateGroupScreen(navController = navController)
        }
        composable("join_group") {
            JoinGroupScreen(navController = navController)
        }
        composable("challenge") {
            ChallengeScreen(navController = navController)
        }
        composable("ranking") {
            RankingScreen(navController = navController)
        }
        composable("streak") {
            StreakScreen(navController = navController)
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }
        composable("photo_proof") {
            PhotoProofScreen(navController = navController)
        }
    }
}
