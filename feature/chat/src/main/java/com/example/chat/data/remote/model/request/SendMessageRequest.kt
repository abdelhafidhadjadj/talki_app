package com.example.chat.data.remote.model.request


import com.google.gson.annotations.SerializedName

data class SendMessageRequest(
    @SerializedName("content")
    val content: String,

    @SerializedName("encrypted_content")
    val encryptedContent: String?
)