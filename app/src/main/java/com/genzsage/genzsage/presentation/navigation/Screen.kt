package com.genzsage.genzsage.presentation.navigation




sealed class Screen(val route: String) {
    // Screens which do not have BOTTOM APP BAR
    object Splash: Screen("splash_screen")
    object Login: Screen("login_screen")
    object Register: Screen("register/{step}") {
        fun createRoute(step: Int) = "register/$step"
    }
    object Logout: Screen("logout_screen")


    // Screens which have BOTTOM APP BAR
    object Home: Screen("home_screen")
    object Profile: Screen("profile_screen")
    object Settings: Screen("settings_screen")
    object Chat: Screen("chat_screen")
    object GlobalFeed: Screen("global_feed_screen")


}