package com.example.auth.data.remote.model.response

import com.google.gson.annotations.SerializedName

/**
 * Response model for authentication endpoints that return tokens
 * Used by: POST /auth/login, POST /auth/confirm-otp, POST /auth/reset-password-otp
 */
data class AuthResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String,

    @SerializedName("user")
    val user: User
)