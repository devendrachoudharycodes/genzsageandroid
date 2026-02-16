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



    fun checkAvailability() {
        viewModelScope.launch {

            // We assume UseCase returns a Result wrapper and handles IO dispatching internally
            checkAvailabilityUseCase()
                .onSuccess {
                }
                .onFailure { error ->

                }
        }
    }

    fun registerSage() {
        viewModelScope.launch {

            registerSageUseCase.register()
                .onSuccess {
                }
                .onFailure { error ->

                }
        }
    }
}