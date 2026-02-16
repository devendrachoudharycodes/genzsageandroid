package com.genzsage.genzsage.presentation.mainapp

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.genzsage.genzsage.data.local.repository.TokenRepositoryImpl
import com.genzsage.genzsage.data.network.dto.RefreshTokenRequest
import com.genzsage.genzsage.domain.model.Resource
import com.genzsage.genzsage.domain.repository.AuthRepository
import com.genzsage.genzsage.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class MainViewModel @Inject constructor(
    private val tokenRepositoryImpl: TokenRepositoryImpl,
    private val authRepositoryImpl: AuthRepository // Using the interface we refactored
) : ViewModel() {

    // The state the UI will observe to decide which screen to show first
    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination = _startDestination.asStateFlow()

    init {
        checkAuthentication()
    }

    private fun checkAuthentication() {
        viewModelScope.launch {
            // 1. Get the local token
            val localToken = tokenRepositoryImpl.getRefreshToken().first()

            if (localToken == null) {
                // No token? Go to Login
                _startDestination.value = Screen.Login.route
            } else {
                // 2. We have a token, try to refresh it to verify validity
                // We'll use the RefreshTokenRequest matching your AuthApi
                val request = RefreshTokenRequest(
                    refreshToken = localToken,
                    deviceId = Build.ID,
                    otherMetaData = "android"
                )



               val resp= authRepositoryImpl.refreshToken(request)

                resp.fold(onFailure = {
                    _startDestination.value=Screen.Login.route
                },
                    onSuccess = {
                        _startDestination.value=Screen.Home.route
                    })
            }
        }
    }
}