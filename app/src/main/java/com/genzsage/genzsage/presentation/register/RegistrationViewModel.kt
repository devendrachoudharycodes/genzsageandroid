package com.genzsage.genzsage.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.genzsage.genzsage.domain.model.RegisterSageState
import com.genzsage.genzsage.domain.usecase.CheckAvailabilityUseCase
import com.genzsage.genzsage.domain.usecase.RegisterSageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val checkAvailabilityUseCase: CheckAvailabilityUseCase,
    private val registerSageUseCase: RegisterSageUseCase
) : ViewModel() {

    private val _uiState=MutableStateFlow<RegistrationState>(RegistrationState())
    val uiState=_uiState.asStateFlow()

    fun checkAvailability() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // We assume UseCase returns a Result wrapper and handles IO dispatching internally
            checkAvailabilityUseCase(uiState.value.regsisterSageState)
                .onSuccess {
                    clearErrors()
                    _uiState.update{it->
                        it.copy(regsitrationStep = RegistrationStep.SECURITY)
                    }}
                .onFailure { error ->
                    _uiState.update {
                        registrationState -> registrationState.copy(credentialError = error.message)
                    }
                }
            _uiState.update { it.copy(isLoading = false) }

        }
    }

    fun securitySet(){
        _uiState.update { it.copy(regsitrationStep = RegistrationStep.PERSONAL) }
    }


    fun registerSage() {
        viewModelScope.launch {
            _uiState.update { it -> it.copy(isLoading = true) }

            registerSageUseCase.register(_uiState.value.regsisterSageState)
                .onSuccess {
                    clearErrors()
                    _uiState.update {
                        it -> it.copy(regsitrationStep = RegistrationStep.SUCCESSFUL)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        registrationState -> registrationState.copy(personalError = error.message)
                    }
                }
            _uiState.update { it -> it.copy(isLoading = false) }
        }
    }

    fun clearErrors(){
        _uiState.update {
            it -> it.copy(credentialError = null, securityError = null, personalError = null)
        }
    }
}

