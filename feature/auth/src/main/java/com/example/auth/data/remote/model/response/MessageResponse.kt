package com.example.auth.data.remote.model.response

import com.google.gson.annotations.SerializedName

/**
 * Generic message response from backend
 */
data class MessageResponse(
    @SerializedName("message")
    val message: String
)