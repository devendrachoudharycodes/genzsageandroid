package com.genzsage.genzsage.data.network.dto

import kotlinx.serialization.Serializable


@Serializable
data class SageAvailabilityRequest (
    val identity: String,
    val email: String,
    val phoneNumber: String,
    val country: String
)
///this is dummmy