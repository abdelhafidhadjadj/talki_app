package com.example.auth.data.remote.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request model for reset password
 * Maps to backend POST /auth/reset-password endpoint
 */
data class ResetPasswordRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("otp")
    val otp: String,

    @SerializedName("newPassword")
    val newPassword: String,
)