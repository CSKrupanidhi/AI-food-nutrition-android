package com.krupanidhi.healthlensapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.krupanidhi.healthlensapp.presentation.analysis.AnalysisScreen
import com.krupanidhi.healthlensapp.presentation.result.ResultScreen
import com.krupanidhi.healthlensapp.presentation.scanner.ScannerScreen
import com.krupanidhi.healthlensapp.presentation.scanner_entry.FoodScannerEntryScreen
import com.krupanidhi.healthlensapp.ui.screens.home.HomeScreen
import com.krupanidhi.healthlensapp.ui.screens.login.LoginScreen
import com.krupanidhi.healthlensapp.ui.screens.profile.ProfileScreen
import com.krupanidhi.healthlensapp.ui.screens.splash.SplashScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onProfileClicked = { navController.navigate(Screen.Profile.route) },
                onFoodScannerClicked = { navController.navigate("food_scanner_entry") },
                onMedicineScannerClicked = { /* TODO: Medicine flow */ }
            )
        }
        composable("food_scanner_entry") {
            FoodScannerEntryScreen(navController = navController)
        }
        composable(
            route = Screen.Scanner.route,
            arguments = listOf(navArgument("scanType") { type = NavType.StringType })
        ) { backStackEntry ->
            val scanType = backStackEntry.arguments?.getString("scanType") ?: "barcode"
            ScannerScreen(navController = navController, scanType = scanType)
        }
        composable(Screen.Analysis.route) { // New route
            // Pass the navController to AnalysisScreen as it now requires it for the "Scan Another Product" button
            AnalysisScreen(navController = navController)
        }
        composable(Screen.Result.route) {
            ResultScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}
