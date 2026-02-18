package com.genzsage.genzsage.presentation.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.genzsage.genzsage.presentation.customcomponents.CustomTextField
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun RegisterScreen(onRegistrationSuccessful: () -> Unit,
                   viewModel: RegistrationViewModel=hiltViewModel()) {
        val state=viewModel.uiState.collectAsState()

    when(state.value.regsitrationStep){
       RegistrationStep.CREDENTIAL ->{
           CredentialScreen(viewModel=viewModel)
       }
        RegistrationStep.SECURITY  ->{
            SecurityScreen(viewModel=viewModel)
        }
        RegistrationStep.PERSONAL -> {
            PersonalScreen(viewModel=viewModel)
        }
        RegistrationStep.SUCCESSFUL ->{
            LaunchedEffect(Unit) {
                onRegistrationSuccessful()
            }        }
    }

}

@Composable
fun CredentialScreen(modifier: Modifier = Modifier,viewModel: RegistrationViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // --- 1. Identity Field ---
        val identityResult = viewModel.identityValidation
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            text = viewModel.identity,
            onValueChange = { viewModel.identity = it },
            leadingIcon = Icons.Default.Person,
            label = "Identity (Username)",
            placeholder = "Ex: sage_master",
            // Check if Valid
            isValid = identityResult is ValidationResult.Valid,
            // Extract error message if Invalid
            errorMessage = (identityResult as? ValidationResult.Invalid)?.error,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. Email Field ---
        val emailResult = viewModel.emailValidation
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            text = viewModel.email,
            onValueChange = { viewModel.email = it },
            leadingIcon = Icons.Default.Email,
            label = "Email Address",
            placeholder = "Ex: hello@genzsage.com",
            isValid = emailResult is ValidationResult.Valid,
            errorMessage = (emailResult as? ValidationResult.Invalid)?.error,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- 3. Phone Field ---
        val phoneResult = viewModel.phoneValidation
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            text = viewModel.phone,
            onValueChange = { viewModel.phone = it },
            leadingIcon = Icons.Default.Phone,
            label = "Phone Number",
            placeholder = "Ex: +91 9876543210",
            isValid = phoneResult is ValidationResult.Valid,
            errorMessage = (phoneResult as? ValidationResult.Invalid)?.error,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- Submit Button ---
        Button(
            onClick = { onNavigateNext() },
            enabled = viewModel.isFormValid, // Disable if validations fail
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Check Availability")
        }
    }
}


@Composable
fun SecurityScreen(modifier: Modifier = Modifier,viewModel: RegistrationViewModel) {
    Text("secur")
}

@Composable
fun PersonalScreen(modifier: Modifier = Modifier,viewModel: RegistrationViewModel) {
    Text("pers")
}