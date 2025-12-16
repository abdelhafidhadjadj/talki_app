package com.example.auth.data.remote.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request model for forgot password
 * Maps to backend POST /auth/forgot-password endpoint
 */
data class ForgotPasswordRequest(
    @SerializedName("email")
    val email: String,
)