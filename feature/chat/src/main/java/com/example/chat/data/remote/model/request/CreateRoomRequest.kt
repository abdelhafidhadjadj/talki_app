package com.example.chat.data.remote.model.request

import com.google.gson.annotations.SerializedName

data class CreateRoomRequest(
    @SerializedName("name")
    val name: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("room_type")
    val roomType: String,

    @SerializedName("avatar_url")
    val avatarUrl: String?,

)

