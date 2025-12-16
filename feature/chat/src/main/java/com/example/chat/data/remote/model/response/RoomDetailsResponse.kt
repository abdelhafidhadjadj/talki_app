package com.example.chat.data.remote.model.response


import com.google.gson.annotations.SerializedName

data class RoomDetailsResponse(
    @SerializedName("room")
    val room: ChatRoomResponse,

    @SerializedName("members")
    val members: List<RoomMemberResponse>,

    @SerializedName("userRole")
    val userRole: String // "admin" or "member"
)

data class RoomMemberResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("online_status")
    val onlineStatus: Boolean?,

    @SerializedName("last_seen")
    val lastSeen: String?,

    @SerializedName("role")
    val role: String, // "admin" or "member"

    @SerializedName("joined_at")
    val joinedAt: String
)