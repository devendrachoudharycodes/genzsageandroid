package com.genzsage.genzsage.data.local.securitydatastore

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CryptoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val PREF_FILE_NAME = "secure_crypto_keys"
    private val MASTER_KEY_URI = "android-keystore://master_key"

    // Initialize Tink AEAD (Authenticated Encryption)
    private val aead: Aead by lazy {
        AndroidKeysetManager.Builder()
            .withSharedPref(context, "master_key_preference", PREF_FILE_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    /**
     * Encrypts a plain string and returns a Base64 encoded string.
     */
    fun encrypt(data: String): String {
        val encryptedBytes = aead.encrypt(data.toByteArray(), null)
        return Base64.getEncoder().encodeToString(encryptedBytes)
    }

    /**
     * Decrypts a Base64 encoded string and returns the original plain string.
     * Returns null if decryption fails.
     */
    fun decrypt(encryptedData: String): String? {
        return try {
            val encryptedBytes = Base64.getDecoder().decode(encryptedData)
            val decryptedBytes = aead.decrypt(encryptedBytes, null)
            String(decryptedBytes)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}