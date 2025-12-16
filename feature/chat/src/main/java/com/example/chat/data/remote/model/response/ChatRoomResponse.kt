package com.example.chat.data.remote.model.response

import com.google.gson.annotations.SerializedName

data class ChatRoomResponse(
    @SerializedName("id")
    val id: String?, // Made nullable to handle API errors gracefully

    @SerializedName("name")
    val name: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("room_type")
    val roomType: String?, // "direct" or "group"

    @SerializedName("avatar_url")
    val avatarUrl: String?,

    @SerializedName("created_by")
    val createdBy: String?,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?,

    // From room_list_view
    @SerializedName("member_count")
    val memberCount: Int? = null,

    @SerializedName("last_message_content")
    val lastMessageContent: String? = null,

    @SerializedName("last_message_sender")
    val lastMessageSender: String? = null,

    @SerializedName("last_message_time")
    val lastMessageTime: String? = null,

    @SerializedName("unread_count")
    val unreadCount: Int? = null,

    // For direct messages
    @SerializedName("other_user_id")
    val otherUserId: String? = null,

    @SerializedName("other_user_username")
    val otherUserUsername: String? = null,

    @SerializedName("other_user_email")
    val otherUserEmail: String? = null,

    @SerializedName("other_user_online")
    val otherUserOnline: Boolean? = null
)