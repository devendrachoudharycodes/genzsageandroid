package com.genzsage.genzsage.domain.usecase

import com.genzsage.genzsage.data.network.dto.SageAvailabilityRequest
import com.genzsage.genzsage.domain.model.RegisterSageState
import com.genzsage.genzsage.domain.repository.AuthRepository
import com.genzsage.genzsage.domain.validator.EmailValidator
import com.genzsage.genzsage.domain.validator.IdentityValidator
import com.genzsage.genzsage.domain.validator.PhoneNumberValidator
import com.genzsage.genzsage.domain.validator.ValidationResult
import javax.inject.Inject

// Define the error types for the UI to handle
enum class ValidationErrorType {
    EMAIL, PHONE, IDENTITY
}

// Custom Exception to carry the Field Type back to the ViewModel
class ValidationException(
    val errorType: ValidationErrorType,
    override val message: String
) : Exception(message)

class CheckAvailabilityUseCase @Inject constructor(
    private val repository: AuthRepository,
    // Inject instances of your validators
    private val emailValidator: EmailValidator,
    private val phoneValidator: PhoneNumberValidator,
    private val identityValidator: IdentityValidator
) {
    suspend operator fun invoke(request: RegisterSageState): Result<Boolean> {

        // 1. Validate Email
        val emailResult = emailValidator.validateInput(request.email, "Invalid Email Address")
        if (emailResult is ValidationResult.Invalid) {
            return Result.failure(
                ValidationException(ValidationErrorType.EMAIL, emailResult.error)
            )
        }

        // 2. Validate Phone
        // Note: Assuming validateInput takes (input, errorMsg)
        val phoneResult = phoneValidator.validateInput(request.phoneNumber, "Invalid Phone Number")
        if (phoneResult is ValidationResult.Invalid) {
            return Result.failure(
                ValidationException(ValidationErrorType.PHONE, phoneResult.error)
            )
        }

        // 3. Validate Identity
        val identityResult = identityValidator.validateInput(request.identity, "Identity cannot be empty")
        if (identityResult is ValidationResult.Invalid) {
            return Result.failure(
                ValidationException(ValidationErrorType.IDENTITY, identityResult.error)
            )
        }

        // 4. Network Call (Only runs if all validations pass)
        return try {
            repository.checkIfAvailable(
                SageAvailabilityRequest(
                    email = request.email,
                    identity = request.identity,
                    phoneNumber = request.phoneNumber, // You might want to use formatted number if available
                    country = request.country
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}