package com.genzsage.genzsage.domain.validator



import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberType

object PhoneNumberValidator {

    private val phoneUtil = PhoneNumberUtil.getInstance()
    private const val DEFAULT_REGION = "IN" // Use the default country code for parsing

    data class PhoneValidationResult(
        val isValid: Boolean,
        val formattedNumber: String? = null,
        val error: String? = null
    )

    fun validate(rawNumber: String?, countryCode: String = DEFAULT_REGION): PhoneValidationResult {
        if (rawNumber.isNullOrBlank()) {
            return PhoneValidationResult(false, error = "Phone number cannot be empty.")
        }

        return try {
            val numberProto = phoneUtil.parse(rawNumber, countryCode.uppercase())

            if (!phoneUtil.isValidNumber(numberProto)) {
                return PhoneValidationResult(false, error = "Invalid number format for $countryCode.")
            }

            // Optional: You might only want to accept MOBILE numbers
            val type = phoneUtil.getNumberType(numberProto)
            if (type != PhoneNumberType.MOBILE && type != PhoneNumberType.FIXED_LINE_OR_MOBILE) {
                return PhoneValidationResult(false, error = "Please enter a mobile phone number.")
            }

            // If valid, format it to the E.164 standard for clean storage
            val formatted = phoneUtil.format(numberProto, PhoneNumberFormat.E164)

            PhoneValidationResult(true, formattedNumber = formatted)

        } catch (e: Exception) {
            // Catches exceptions like when the input is clearly not a phone number
            PhoneValidationResult(false, error = "Invalid phone number structure.")
        }
    }
}