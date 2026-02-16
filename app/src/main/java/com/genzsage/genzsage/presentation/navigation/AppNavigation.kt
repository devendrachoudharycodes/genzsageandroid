package com.genzsage.genzsage.presentation.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable


@Composable
fun AppNavigation(navController:NavHostController,startDestination:String) {

    NavHost(navController = navController, startDestination =startDestination) {

            composable(Screen.Home.route) { Text("Home Screen") }
            composable(Screen.Login.route) { Text("LoginScreen") }
            composable(Screen.Register.route) { Text("RegisterScreen") }
            composable(Screen.Logout.route) { Text("LogoutScreen") }
            composable(Screen.Profile.route) { Text("ProfileScreen") }
            composable(Screen.Settings.route) { Text("SettingsScreen") }
            composable(Screen.Chat.route) { Text("ChatScreen") }
            composable(Screen.GlobalFeed.route) { Text("GlobalFeedScreen") }
        }



}

