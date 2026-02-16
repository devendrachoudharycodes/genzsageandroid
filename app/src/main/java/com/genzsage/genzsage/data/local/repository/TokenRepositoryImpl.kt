package com.genzsage.genzsage.data.local.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.genzsage.genzsage.data.local.datastore.authDataStore
import com.genzsage.genzsage.data.local.securitydatastore.CryptoManager
import com.genzsage.genzsage.domain.repository.TokenRepoInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class TokenRepositoryImpl @Inject constructor(
    private val cryptoManager: CryptoManager,
    @ApplicationContext private val context: Context
) : TokenRepoInterface {

    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token_secure")
    private val store = context.authDataStore

    // In-memory storage for Access Token (Volatile)
    private var accessToken: String? = null

    override fun getAccessToken(): Flow<String?> = flow {
        emit(accessToken)
    }

    override fun getRefreshToken(): Flow<String?> {
        // Observe DataStore changes directly
        return store.data.map { preferences ->
            val encryptedString = preferences[REFRESH_TOKEN_KEY]

            if (encryptedString != null) {
                // Pass the encrypted String directly to CryptoManager
                // It handles Base64 decoding and Tink decryption internally now
                cryptoManager.decrypt(encryptedString)
            } else {
                null
            }
        }
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        this.accessToken = accessToken

        // 1. Encrypt (CryptoManager now handles the Base64 encoding internally)
        val encryptedRefreshToken = cryptoManager.encrypt(refreshToken)

        // 2. Save to DataStore
        store.edit { prefs ->
            prefs[REFRESH_TOKEN_KEY] = encryptedRefreshToken
        }
    }

    override suspend fun clearTokens() {
        accessToken = null
        store.edit { it.clear() }
    }

    override fun getAccessTokenDirect(): String? {
        return accessToken
    }
}