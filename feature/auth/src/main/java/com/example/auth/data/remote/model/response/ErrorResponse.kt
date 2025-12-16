package com.example.auth.data.remote.model.response

import com.google.gson.annotations.SerializedName

/**
 * Error response model from backend
 */
data class ErrorResponse(
    @SerializedName("error")
    val error: String? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("statusCode")
    val statusCode: Int? = null
)