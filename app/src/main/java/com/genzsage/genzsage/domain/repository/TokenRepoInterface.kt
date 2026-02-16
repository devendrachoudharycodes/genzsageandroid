package com.genzsage.genzsage.domain.repository

import kotlinx.coroutines.flow.Flow

interface TokenRepoInterface {
    fun getAccessToken() : Flow<String?>
    fun getRefreshToken(): Flow<String?>
    suspend fun saveTokens(accessToken: String, refreshToken: String)
    suspend fun clearTokens()

    fun getAccessTokenDirect():String?
}