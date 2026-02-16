package com.genzsage.genzsage.presentation.register

import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun RegisterScreen(onRegistrationSuccessful: () -> Unit) {
    val viewModel: RegistrationViewModel = hiltViewModel()



}

