package com.example.auth.data.remote.model.request


import com.google.gson.annotations.SerializedName

/**
 * Request model for user registration
 * Maps to backend POST /auth/register-password endpoint
 */
data class RegisterRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("username")
    val username: String
)