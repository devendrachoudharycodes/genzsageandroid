package com.genzsage.genzsage.data.network.api

import com.genzsage.genzsage.data.network.dto.AuthResponse
import com.genzsage.genzsage.data.network.global.GlobalResponseDTO
import com.genzsage.genzsage.data.network.dto.LoginRequest
import com.genzsage.genzsage.data.network.dto.LogoutRequest
import com.genzsage.genzsage.data.network.dto.RefreshTokenRequest
import com.genzsage.genzsage.data.network.dto.RegisterSageRequest
import com.genzsage.genzsage.data.network.dto.SageAvailabilityRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST


interface AuthApi {
    @POST("/api/v1/auth/checkAvailability")
    suspend fun checkAvailability(
        @Body request: SageAvailabilityRequest
    ): Response<GlobalResponseDTO<Boolean>>


    @POST("/api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterSageRequest
    ): Response<GlobalResponseDTO<AuthResponse>>

    @POST("/api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<GlobalResponseDTO<AuthResponse>>

    @POST("/api/v1/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<GlobalResponseDTO<AuthResponse>>

    @POST("/api/v1/auth/logout")
    suspend fun logout(
        @Body request: LogoutRequest
    ): Response<GlobalResponseDTO<Boolean>>


}