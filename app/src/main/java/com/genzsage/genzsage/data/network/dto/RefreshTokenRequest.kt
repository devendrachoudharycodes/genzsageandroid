package com.genzsage.genzsage.data.network.dto

import kotlinx.serialization.Serializable


@Serializable
data class RefreshTokenRequest(
    private val refreshToken: String,
    private val deviceId:String,
    private val otherMetaData: String
)
