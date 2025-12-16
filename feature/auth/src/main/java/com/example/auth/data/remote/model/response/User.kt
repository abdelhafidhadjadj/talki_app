package com.example.auth.data.remote.model.response


import com.google.gson.annotations.SerializedName

/**
 * User data model matching backend User entity
 */
data class User(
    @SerializedName("id")
    val id: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("email_confirmed")
    val emailConfirmed: Boolean = false,

    @SerializedName("biometric_enabled")
    val biometricEnabled: Boolean = false,

    @SerializedName("is_active")
    val isActive: Boolean = true
)