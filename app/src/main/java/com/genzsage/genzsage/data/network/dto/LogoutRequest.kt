package com.genzsage.genzsage.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LogoutRequest (
    val refreshToken: String
)
