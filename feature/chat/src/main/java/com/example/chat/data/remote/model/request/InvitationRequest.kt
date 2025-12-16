package com.example.chat.data.remote.model.request

import com.google.gson.annotations.SerializedName

data class SendInvitationRequest(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("message")
    val message: String? = null
)

data class RespondInvitationRequest(
    @SerializedName("status")
    val status: String // "accepted" or "declined"
)