package com.example.auth.data.remote.model.response

import com.google.gson.annotations.SerializedName

/**
 * Response model for registration endpoint
 * Maps to backend POST /auth/register-password response
 */
data class RegisterResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("user")
    val user: User
)