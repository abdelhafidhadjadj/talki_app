package com.example.auth.data.remote.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request model for OTP verification
 * Maps to backend POST /auth/confirm-otp endpoint
 */
data class ConfirmOtpRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("code")
    val code: String
)