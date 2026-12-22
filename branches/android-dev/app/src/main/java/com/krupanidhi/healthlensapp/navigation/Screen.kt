package com.krupanidhi.healthlensapp.navigation

/**
 * A sealed class that defines all the navigation routes in the app.
 * This provides type safety and centralizes route management.
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Login : Screen("login_screen")
    object Home : Screen("home_screen")
    object Profile : Screen("profile_screen")
    object Scanner : Screen("scanner_screen/{scanType}") { // Pass the scan type (food/medicine)
        fun createRoute(scanType: String) = "scanner_screen/$scanType"
    }
    object Analysis : Screen("analysis_screen")
    object Result : Screen("result_screen")
}
