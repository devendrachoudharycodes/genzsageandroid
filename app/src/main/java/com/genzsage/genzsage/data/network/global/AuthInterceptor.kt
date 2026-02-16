package com.genzsage.genzsage.data.network.global

import com.genzsage.genzsage.data.local.repository.TokenRepositoryImpl
import com.genzsage.genzsage.data.local.securitydatastore.CryptoManager
import com.genzsage.genzsage.domain.repository.TokenRepoInterface
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenRepositoryImpl: TokenRepositoryImpl
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 1. Better Exclusion Logic: Check for a custom header rather than checking the URL string.
        // If the request has "No-Auth", proceed without adding token.
        if (request.header("No-Auth") != null) {
            return chain.proceed(request.newBuilder().removeHeader("No-Auth").build())
        }

        val accessToken = tokenRepositoryImpl.getAccessTokenDirect()

        // 2. Attach Token if available
        val newRequest = if (!accessToken.isNullOrEmpty()) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $accessToken") // Standard Bearer format
                .build()
        } else {
            request
        }

        return chain.proceed(newRequest)
    }
}