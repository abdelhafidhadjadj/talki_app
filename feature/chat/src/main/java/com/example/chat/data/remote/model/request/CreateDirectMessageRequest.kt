package com.example.chat.data.remote.model.request


import com.google.gson.annotations.SerializedName

data class CreateDirectMessageRequest(
    @SerializedName("other_user_id")
    val otherUserId: String
)