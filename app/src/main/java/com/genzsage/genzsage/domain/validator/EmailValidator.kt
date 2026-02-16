package com.genzsage.genzsage.domain.validator



import android.util.Patterns

object EmailValidator {

    data class EmailValidationResult(
        val isValid: Boolean,
        val normalizedEmail: String? = null,
        val error: String? = null
    )

    fun validate(rawEmail: String?): EmailValidationResult {
        if (rawEmail.isNullOrBlank()) {
            return EmailValidationResult(
                isValid = false,
                error = "Email address cannot be empty."
            )
        }

        val trimmed = rawEmail.trim()

        return if (Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            // normalize email to lowercase for consistent storage
            EmailValidationResult(
                isValid = true,
                normalizedEmail = trimmed.lowercase()
            )
        } else {
            EmailValidationResult(
                isValid = false,
                error = "Invalid email address format."
            )
        }
    }
}