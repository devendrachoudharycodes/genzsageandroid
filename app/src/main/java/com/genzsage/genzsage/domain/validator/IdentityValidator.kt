package com.genzsage.genzsage.domain.validator

import javax.inject.Inject

class IdentityValidator @Inject constructor() : InputValidator {

    override fun validateInput(input: String?, errorMsg: String): ValidationResult {
        // 1. Check for null or blank
        if (input.isNullOrBlank()) {
            return ValidationResult.Invalid("Identity cannot be empty")
        }

        // 2. Normalize the input (Trim whitespace)
        val trimmed = input.trim()

        // 3. Return Valid with the normalized data
        // This 'data' field will be your clean string for the API/Database
        return ValidationResult.Valid
    }
}