package com.genzsage.genzsage.data.network.dto

import kotlinx.serialization.Serializable


@Serializable
data class AuthResponse (
     val accessToken: String,
     val refreshToken: String
    )
