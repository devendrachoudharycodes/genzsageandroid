package com.genzsage.genzsage.core.security


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

// 1. Setup DataStore
val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // --- RAM STORAGE (Access Token) ---
    // Safe because it vanishes if the app is killed/backgrounded too long and only need for life of 15 mins
    private var _accessToken: String? = null

    fun saveAccessToken(token: String) {
        _accessToken = token
    }

    fun getAccessToken(): String? = _accessToken

    // --- ENCRYPTED DISK STORAGE (Refresh Token) ---

    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token_secure")
    private val PREF_FILE_NAME = "secure_auth_prefs"
    private val MASTER_KEY_URI = "android-keystore://master_key"

    // Initialize Tink AEAD (Authenticated Encryption)
    // This creates a key inside the Android Hardware Keystore that essentially "locks" your data.
    private val aead: Aead by lazy {
        AndroidKeysetManager.Builder()
            .withSharedPref(context, "master_key_preference", PREF_FILE_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)    }

    suspend fun saveRefreshToken(token: String) {
        // 1. Encrypt the token
        val encryptedBytes = aead.encrypt(token.toByteArray(), null)
        // 2. Encode to Base64 to store as a String
        val encryptedString = Base64.getEncoder().encodeToString(encryptedBytes)

        // 3. Save to DataStore
        context.authDataStore.edit { prefs ->
            prefs[REFRESH_TOKEN_KEY] = encryptedString
        }
    }

    suspend fun getRefreshToken(): String? {
        val encryptedString = context.authDataStore.data.map { prefs ->
            prefs[REFRESH_TOKEN_KEY]
        }.first() ?: return null

        return try {
            // 1. Decode Base64
            val encryptedBytes = Base64.getDecoder().decode(encryptedString)
            // 2. Decrypt using Tink
            val decryptedBytes = aead.decrypt(encryptedBytes, null)
            String(decryptedBytes)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun clearTokens() {
        _accessToken = null
        context.authDataStore.edit { it.clear() }
    }
}