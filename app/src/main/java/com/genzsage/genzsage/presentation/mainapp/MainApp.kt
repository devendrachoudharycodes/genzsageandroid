package com.genzsage.genzsage.presentation.mainapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.genzsage.genzsage.presentation.navigation.AppNavigation
import com.genzsage.genzsage.presentation.navigation.Screen

@Composable
fun MainApp(
    splashScreen: SplashScreen, // You have this passed from MainActivity
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController: NavHostController = rememberNavController()

    // Observe the destination logic from ViewModel
    val startDestination by viewModel.startDestination.collectAsState()
    splashScreen.setKeepOnScreenCondition {
        startDestination==null
    }

    // 1. Logic for UI elements visibility
    // We check this here, but the Scaffold won't show until startDestination is non-null
    val isBottomAppBarVisible = startDestination != null && startDestination !in listOf(
        Screen.Login.route,
        Screen.Register.route,
        Screen.Splash.route
    )

    // 2. Conditional Rendering
    if (startDestination == null) {
        // While waiting, we return nothing.
        // The Activity's splashScreen.setKeepOnScreen handles the visual.
        return
    }

    // 3. The Scaffold only displays once startDestination is ready
    Scaffold(
        bottomBar = {
            if (isBottomAppBarVisible) {
                // BottomNavigation(navController)
            }
        }
    ) { innerPadding ->
        // Use the modifier with innerPadding so your screens don't get cut off by the BottomBar
        AppNavigation(
            navController = navController,
            startDestination = startDestination!!
//            modifier = Modifier.padding(innerPadding)
        )
    }
}
