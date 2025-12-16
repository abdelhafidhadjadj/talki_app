package com.example.chat.data.remote.model.response

import com.google.gson.annotations.SerializedName

data class InvitationResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("room_id")
    val roomId: String,

    @SerializedName("inviter_id")
    val inviterId: String,

    @SerializedName("invitee_id")
    val inviteeId: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("room")
    val room: ChatRoomResponse?,

    @SerializedName("inviter")
    val inviter: UserResponse?
)

data class UserSearchResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("online_status")
    val onlineStatus: Boolean? = false
)