package com.example.chat.data.remote.model.response

import com.google.gson.annotations.SerializedName

data class MessageResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("room_id")
    val roomId: String,

    @SerializedName("sender_id")
    val senderId: String?,

    @SerializedName("content")
    val content: String,

    @SerializedName("message_type")
    val messageType: String?, // "text", "file", "image", etc.

    @SerializedName("encryption_type")
    val encryptionType: String?,

    @SerializedName("encryption_metadata")
    val encryptionMetadata: Any?,

    @SerializedName("file_url")
    val fileUrl: String?,

    @SerializedName("file_name")
    val fileName: String?,

    @SerializedName("file_size")
    val fileSize: Long?,

    @SerializedName("reply_to")
    val replyTo: String?,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String?,

    @SerializedName("deleted_at")
    val deletedAt: String?,

    // Sender info
    @SerializedName("sender")
    val sender: UserResponse?,

    // Read status
    @SerializedName("read_status")
    val readStatus: ReadStatusResponse?
)

data class UserResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String
)

data class ReadStatusResponse(
    @SerializedName("is_read")
    val isRead: Boolean,

    @SerializedName("is_delivered")
    val isDelivered: Boolean,

    @SerializedName("read_at")
    val readAt: String?,

    @SerializedName("delivered_at")
    val deliveredAt: String?
)