package com.genzsage.genzsage.domain.validator

import com.genzsage.genzsage.domain.validator.ValidationResult

interface InputValidator {
    fun validateInput(input: String?,errorMsg: String): ValidationResult
}