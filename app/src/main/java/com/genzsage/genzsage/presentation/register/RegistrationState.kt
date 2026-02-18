package com.genzsage.genzsage.presentation.register

import com.genzsage.genzsage.domain.model.RegisterSageState

data class RegistrationState(
    val regsisterSageState: RegisterSageState= RegisterSageState(),
    val regsitrationStep: RegistrationStep= RegistrationStep.CREDENTIAL,
    val isLoading: Boolean=false,
    // Error Handling (One for each step as requested)
    val credentialError: String? = null,
    val securityError: String? = null,
    val personalError: String? = null,
    )



enum class RegistrationStep {
    CREDENTIAL,
    SECURITY,
    PERSONAL,
    SUCCESSFUL
}


