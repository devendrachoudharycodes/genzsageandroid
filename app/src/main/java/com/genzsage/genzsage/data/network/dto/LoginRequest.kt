package com.genzsage.genzsage.data.network.dto

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable



@Serializable
data class LoginRequest (
    val identifier:String

)