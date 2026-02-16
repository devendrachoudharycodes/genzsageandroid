package com.genzsage.genzsage.domain.usecase

import com.genzsage.genzsage.data.network.dto.SageAvailabilityRequest
import com.genzsage.genzsage.domain.model.RegisterSageState
import com.genzsage.genzsage.domain.repository.AuthRepository
import com.genzsage.genzsage.domain.validator.EmailValidator
import com.genzsage.genzsage.domain.validator.IdentityValidator
import com.genzsage.genzsage.domain.validator.PhoneNumberValidator
import javax.inject.Inject

// 1. Define specific validation failures so the UI knows WHAT to highlight
sealed class ValidationResult {
    data object Success : ValidationResult()
    data class Failure(val type: ValidationErrorType, val message: String) : ValidationResult()
}

enum class ValidationErrorType {
    EMAIL, PHONE, IDENTITY, UNKNOWN
}

class CheckAvailabilityUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(request: RegisterSageState): Result<Boolean> {
        // 2. Fail Fast: Return the *first* specific error encountered
        // Ideally, collect ALL errors in a list if you want to show multiple red boxes at once.

        val emailResult = EmailValidator.validate(request.email)
        if (!emailResult.isValid) {
            return Result.failure(
                ValidationException(ValidationErrorType.EMAIL, emailResult.error!!)
            )
        }

        val phoneResult = PhoneNumberValidator.validate(request.phoneNumber)
        if (!phoneResult.isValid) {
            return Result.failure(
                ValidationException(ValidationErrorType.PHONE, phoneResult.error!!)
            )
        }

        val identityResult = IdentityValidator.validate(request.identity)
        if (!identityResult.isValid) {
            return Result.failure(
                ValidationException(ValidationErrorType.IDENTITY, identityResult.error!!)
            )
        }

        // 3. Network Call
        return try {
            repository.checkIfAvailable(
                SageAvailabilityRequest(
                    email = request.email,
                    identity = request.identity,
                    phoneNumber = request.phoneNumber,
                    country = request.country
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// Custom Exception to carry the Field Type back to the ViewModel
class ValidationException(
    val errorType: ValidationErrorType,
    override val message: String
) : Exception(message)