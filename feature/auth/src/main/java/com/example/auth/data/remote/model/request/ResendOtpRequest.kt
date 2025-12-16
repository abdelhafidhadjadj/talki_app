package com.example.auth.data.remote.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request model for resending OTP
 * Maps to backend POST /auth/resend-otp endpoint
 */
data class ResendOtpRequest(
    @SerializedName("email")
    val email: String
)