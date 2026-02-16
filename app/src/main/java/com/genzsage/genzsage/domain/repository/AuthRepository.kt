package com.genzsage.genzsage.domain.repository

import com.genzsage.genzsage.data.network.dto.LoginRequest
import com.genzsage.genzsage.data.network.dto.LogoutRequest
import com.genzsage.genzsage.data.network.dto.RefreshTokenRequest
import com.genzsage.genzsage.data.network.dto.RegisterSageRequest
import com.genzsage.genzsage.data.network.dto.SageAvailabilityRequest
import com.genzsage.genzsage.domain.model.RegisterSageState


interface AuthRepository {
    suspend fun checkIfAvailable(request: SageAvailabilityRequest): Result<Boolean>

    suspend fun registerUser(request: RegisterSageState): Result<Boolean>

    suspend fun loginUser(request: LoginRequest): Result<Boolean>

    suspend fun refreshToken(request: RefreshTokenRequest): Result<Boolean>

    suspend fun logoutUser(request: LogoutRequest): Result<Boolean>
}