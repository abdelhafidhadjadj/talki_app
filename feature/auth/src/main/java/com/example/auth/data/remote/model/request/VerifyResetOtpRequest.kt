package com.example.auth.data.remote.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request model for verify reset otp
 * Maps to backend POST /auth/ endpoint
 */
data class VerifyResetOtpRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("otp")
    val otp: String,
)