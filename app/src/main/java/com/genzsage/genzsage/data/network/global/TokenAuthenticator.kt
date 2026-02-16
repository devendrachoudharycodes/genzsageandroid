package com.genzsage.genzsage.data.network.global

import android.os.Build
import com.genzsage.genzsage.data.network.api.AuthApi
import com.genzsage.genzsage.data.network.dto.RefreshTokenRequest
import com.genzsage.genzsage.domain.repository.TokenRepoInterface
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

class TokenAuthenticator @Inject constructor(
    private val tokenRepository: TokenRepoInterface,
    // Use Provider for AuthApi to avoid circular dependency (NetworkModule -> AuthApi -> Authenticator -> NetworkModule)
    private val authApi: Provider<AuthApi>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {

        // 1. Get the token currently in memory
        val currentToken = tokenRepository.getAccessTokenDirect()

        // 2. Check strict locking
        // synchronized ensures only one thread refreshes the token at a time.
        synchronized(this) {

            // 3. Double-Check: Has the token changed while we were waiting for the lock?
            val updatedToken = tokenRepository.getAccessTokenDirect()

            // If the token in memory is different from the one in the failed request,
            // it means another thread has ALREADY refreshed it.
            // We don't need to refresh; we just retry with the new token.
            val failedRequestToken = response.request.header("Authorization")?.replace("Bearer ", "")

            if (updatedToken != failedRequestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $updatedToken")
                    .build()
            }
            // 4. If we are here, we are the designated thread to refresh the token.
            // We use runBlocking because authenticate() is a synchronous method in OkHttp.
            val newRequest = runBlocking {
                val refreshToken = tokenRepository.getRefreshToken().firstOrNull()

                if (refreshToken == null) {
                    tokenRepository.clearTokens()
                    return@runBlocking null // Fail (Trigger logout)
                }

                try {
                    // Call the API
                    val refreshResponse = authApi.get().refreshToken(
                        RefreshTokenRequest(refreshToken, Build.ID, "android")
                    )

                    if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                        val newAccess = refreshResponse.body()?.data?.accessToken
                        val newRefresh = refreshResponse.body()?.data?.refreshToken

                        if (newAccess != null && newRefresh != null) {
                            // Save to repository (Repo handles encryption)
                            tokenRepository.saveTokens(newAccess, newRefresh)

                            // Retry the original request
                            return@runBlocking response.request.newBuilder()
                                .header("Authorization", "Bearer $newAccess")
                                .build()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // If any step failed, clear tokens
                tokenRepository.clearTokens()
                null
            }

            return newRequest
        }
    }
}