package com.genzsage.genzsage.data.network.global

import kotlinx.serialization.Serializable

//@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class GlobalResponseDTO<T>(

    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val timestamp: String, // Good for debugging

    // The successful payload
    val data: T?,

    // The list of errors (only populated on failure)
    val errors: List<String>?
)