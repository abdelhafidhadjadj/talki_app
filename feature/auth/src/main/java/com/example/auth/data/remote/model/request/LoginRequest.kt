package com.example.auth.data.remote.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request model for user login
 * Maps to backend POST /auth/login endpoint
 */
data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)