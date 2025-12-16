package com.example.chat.data.remote.model.request

import com.google.gson.annotations.SerializedName

data class AddMemberRequest(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("role")
    val role: String = "member" // "admin" or "member"
)