package com.genzsage.genzsage.domain.validator

import javax.inject.Inject


class EmailValidator @Inject constructor() : InputValidator {

    override fun validateInput(input: String?, errorMsg: String): ValidationResult {
        if (input.isNullOrBlank()) {
            // Consider passing a localized string resource ID here instead
            return ValidationResult.Invalid("Field cannot be empty")
        }

        val trimmed = input.trim()

        // Improved Regex for Unit Testing (works without Android SDK)
        val emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()

        return if (trimmed.matches(emailPattern)) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errorMsg)
        }
    }
}