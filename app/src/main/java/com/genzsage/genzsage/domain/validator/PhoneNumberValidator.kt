package com.genzsage.genzsage.domain.validator

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberType
import javax.inject.Inject

class PhoneNumberValidator @Inject constructor(
    // If you want to mock the library in tests, you can inject a wrapper here.
    // For simplicity, we use the instance directly as it works well on JVM.
) : InputValidator {

    private val phoneUtil = PhoneNumberUtil.getInstance()
    private val defaultRegion = "IN"

    override fun validateInput(input: String?, errorMsg: String): ValidationResult {
        if (input.isNullOrBlank()) {
            return ValidationResult.Invalid("Phone number cannot be empty")
        }

        return try {
            // 1. Parse the number
            val numberProto = phoneUtil.parse(input, defaultRegion)

            // 2. Check validity
            if (!phoneUtil.isValidNumber(numberProto)) {
                return ValidationResult.Invalid(errorMsg)
            }

            // 3. Check type (Mobile or Fixed Line)
            val type = phoneUtil.getNumberType(numberProto)
            val isMobile = type == PhoneNumberType.MOBILE || type == PhoneNumberType.FIXED_LINE_OR_MOBILE

            if (!isMobile) {
                return ValidationResult.Invalid("Please enter a mobile phone number")
            }


            // Return Valid with the formatted data
            ValidationResult.Valid

        } catch (e: NumberParseException) {
            ValidationResult.Invalid("Invalid phone number format")
        } catch (e: Exception) {
            ValidationResult.Invalid("An unexpected error occurred")
        }
    }
}