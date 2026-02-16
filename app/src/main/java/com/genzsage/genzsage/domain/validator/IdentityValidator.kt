package com.genzsage.genzsage.domain.validator

object IdentityValidator {
    data class IdentityValidationResult(
    val isValid: Boolean,
    val normalizedIdentity: String? = null,
    val error: String? = null
    )

    fun validate(rawIdentity: String?): IdentityValidationResult {
        if(rawIdentity ==null || rawIdentity.isBlank()){
            return IdentityValidationResult(false,null,"Identity cannot be empty")
        }
        val trimmed = rawIdentity?.trim()
        return IdentityValidationResult(true, trimmed,null)
    }
}