package com.genzsage.genzsage.domain.validator


sealed class ValidationResult {

    object Valid : ValidationResult()

    data class Invalid(val error: String) : ValidationResult()

}
