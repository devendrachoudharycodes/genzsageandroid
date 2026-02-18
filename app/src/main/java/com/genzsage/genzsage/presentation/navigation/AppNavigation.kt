package com.genzsage.genzsage.presentation.navigation

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.genzsage.genzsage.domain.validator.EmailValidator
import com.genzsage.genzsage.domain.validator.ValidationResult
import com.genzsage.genzsage.presentation.customcomponents.CustomTextField


@Composable
fun AppNavigation(navController:NavHostController,startDestination:String) {

    NavHost(navController = navController, startDestination =startDestination) {

            composable(Screen.Home.route) { Text("Home Screen") }
        composable(Screen.Login.route) {
            // 1. Fix: Do not leave variables uninitialized.
            // In a real Hilt app, this should come from a ViewModel.
            // For now, we instantiate it (or use remember if it's expensive).
            val emailValidator = remember { EmailValidator() }

            // 2. Fix: Use 'var' with 'by' to allow reassignment.
            // 'val' would make it immutable, preventing you from typing.
            var email by remember { mutableStateOf("") }

            // 3. Fix: Calculate validation result.
            // We check if the result 'is' ValidationResult.Valid to get a Boolean.
            var isEmailValid by remember { mutableStateOf(true) }

            val validationResult = emailValidator.validateInput(email, "Invalid email format")

            CustomTextField(
                modifier = Modifier,
                text = email,

                // 4. Fix: Since we used 'by', 'email' IS the string.
                // We assign 'it' directly to 'email'.
                onValueChange = { email = it
                    isEmailValid = validationResult is ValidationResult.Valid},

                leadingIcon = Icons.Default.Email, // Changed to a relevant icon
                trailingIcon = Icons.Default.Home,

                // 5. Fix: Compare the result type to get a Boolean
                isValid = isEmailValid,

                // Optional: Use the error from the validator, or your hardcoded one
                errorMessage = "Email sahi nahi hai",

                label = "Email Address",
                placeholder = "master@gmail.com",

                // 6. Fix: KeyboardOptions syntax
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
        }
            composable(Screen.Register.route) { Text("RegisterScreen") }
            composable(Screen.Logout.route) { Text("LogoutScreen") }
            composable(Screen.Profile.route) { Text("ProfileScreen") }
            composable(Screen.Settings.route) { Text("SettingsScreen") }
            composable(Screen.Chat.route) { Text("ChatScreen") }
            composable(Screen.GlobalFeed.route) { Text("GlobalFeedScreen") }
        }



}

