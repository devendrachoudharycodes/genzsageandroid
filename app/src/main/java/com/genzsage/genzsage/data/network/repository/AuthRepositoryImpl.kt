package com.genzsage.genzsage.data.network.repository

import android.os.Build
import com.genzsage.genzsage.data.local.repository.TokenRepositoryImpl
import com.genzsage.genzsage.data.network.api.AuthApi
import com.genzsage.genzsage.data.network.dto.LoginRequest
import com.genzsage.genzsage.data.network.dto.LogoutRequest
import com.genzsage.genzsage.data.network.dto.RefreshTokenRequest
import com.genzsage.genzsage.data.network.dto.RegisterSageRequest
import com.genzsage.genzsage.data.network.dto.SageAvailabilityRequest
import com.genzsage.genzsage.data.network.global.GlobalResponseDTO
import com.genzsage.genzsage.domain.model.RegisterSageState
import com.genzsage.genzsage.domain.repository.AuthRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenRepositoryImpl: TokenRepositoryImpl
) : AuthRepository {

    private suspend fun parseErrorMessage(responseBody: okhttp3.ResponseBody?): String {
        return try {
            val jsonString = responseBody?.string() // .string() can only be called once!
            if (jsonString.isNullOrBlank()) return "Unknown server error"

            val dto = Json.decodeFromString<GlobalResponseDTO<Any>>(jsonString)
            dto.errors?.joinToString(" and ") ?: dto.message
        } catch (e: Exception) {
            "Error parsing server response"
        }
    }

    override suspend fun checkIfAvailable(request: SageAvailabilityRequest): Result<Boolean> {
        return try {
            val response = authApi.checkAvailability(request)
            handleResponse(response) { it ?: true }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun registerUser(request: RegisterSageState): Result<Boolean> {
       return try {
           val requestDto=convertSageStateToRegisterRequest(request)
           val response = authApi.register(requestDto)
            handleResponse(response) { data ->
                // If we are here, body.success was true.
                // Check if tokens actually exist in the data payload.
                if (data == null) return@handleResponse false

                // Suspend and save tokens to local storage (DataStore/SharedPreferences)
                tokenRepositoryImpl.saveTokens(data.accessToken, data.refreshToken)

                true // Return success to the Result
            }
       }catch (e: Exception){
         Result.failure(e)
       }
    }







    override suspend fun loginUser(request: LoginRequest): Result<Boolean> {
        return try {
            val response = authApi.login(request)
            handleResponse(response) { data ->
                data?.let {
                    tokenRepositoryImpl.saveTokens(it.accessToken, it.refreshToken)
                    true
                } ?: false
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshToken(request: RefreshTokenRequest): Result<Boolean> {
        return try {
            val response = authApi.refreshToken(request)
            handleResponse(response) { data ->
                data?.let {
                    tokenRepositoryImpl.saveTokens(it.accessToken, it.refreshToken)
                    true
                } ?: false
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logoutUser(request: LogoutRequest): Result<Boolean> {
        return try {
            val response = authApi.logout(request)
            if (response.isSuccessful && response.body()?.success == true) {
                tokenRepositoryImpl.clearTokens()
                Result.success(true)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generic handler to reduce boilerplate.
     * It checks for HTTP success, then DTO success, then transforms the data.
     */

    private suspend fun <T, R> handleResponse(
        response: retrofit2.Response<GlobalResponseDTO<T>>,
        transform: suspend(T?) -> R
    ): Result<R> {
        if (!response.isSuccessful) {
            val errorMsg = parseErrorMessage(response.errorBody())
            return Result.failure(Exception(errorMsg))
        }

        val body = response.body() ?: return Result.failure(Exception("Empty response body"))

        if (!body.success) {
            val msg = body.errors?.joinToString(" and ") ?: body.message
            return Result.failure(Exception(msg))
        }

        // 4. THE HAPPY PATH (Flat and clean)
        return Result.success(transform(body.data))
    }

    fun convertSageStateToRegisterRequest(req: RegisterSageState): RegisterSageRequest {
        return RegisterSageRequest(
            identity = req.identity,
            email = req.email,
            phoneNumber = req.phoneNumber,
            profileName = req.profileName,
            country = req.country,
            password = req.password,
            birthDate = req.birthdate,
            bio = req.bio,
            isPrivate = req.private,
            profilePicUrl = "",
            deviceInfo =Build.ID,
            otherMeta = "android"
        )
    }

}