package com.example.chat.data.mapper

import android.util.Log
import com.example.chat.data.remote.model.response.ChatRoomResponse
import com.example.chat.data.remote.model.response.MessageResponse
import com.example.chat.domain.model.ChatRoom
import com.example.chat.domain.model.EncryptionMethod
import com.example.chat.domain.model.Message

private const val TAG = "ChatMappers"

/**
 * Convert ChatRoomResponse to ChatRoom domain model
 */
fun ChatRoomResponse.toDomain(currentUserId: String? = null): ChatRoom? {
    // Log the response to debug
    Log.d(TAG, "Mapping ChatRoomResponse: id=$id, name=$name, roomType=$roomType")

    // Validate required fields
    if (id.isNullOrBlank()) {
        Log.e(TAG, "ChatRoom ID is null or blank, skipping: $this")
        return null
    }

    if (createdBy.isNullOrBlank()) {
        Log.e(TAG, "ChatRoom createdBy is null or blank, skipping: $this")
        return null
    }

    if (createdAt.isNullOrBlank()) {
        Log.e(TAG, "ChatRoom createdAt is null or blank, skipping: $this")
        return null
    }

    // Create lastMessage from the response fields if available
    val lastMsg = if (!lastMessageContent.isNullOrBlank() &&
        !lastMessageSender.isNullOrBlank() &&
        !lastMessageTime.isNullOrBlank()) {
        Message(
            id = "", // We don't have message ID from room list
            roomId = id,
            senderId = "", // We don't have sender ID from room list
            senderName = lastMessageSender,
            content = lastMessageContent,
            encryptedContent = null,
            encryptionMethod = null,
            timestamp = lastMessageTime,
            isOwnMessage = false
        )
    } else {
        null
    }

    return ChatRoom(
        id = id,
        name = name ?: otherUserUsername ?: "Unnamed Chat",
        description = description,
        createdBy = createdBy,
        createdAt = createdAt,
        memberCount = memberCount ?: 0,
        lastMessage = lastMsg,
        unreadCount = unreadCount ?: 0
    )
}

/**
 * Convert MessageResponse to Message domain model
 */
fun MessageResponse.toDomain(currentUserId: String? = null): Message? {
    // Validate required fields
    if (id.isNullOrBlank()) {
        Log.e(TAG, "Message ID is null or blank, skipping")
        return null
    }

    if (roomId.isNullOrBlank()) {
        Log.e(TAG, "Message roomId is null or blank, skipping")
        return null
    }

    if (createdAt.isNullOrBlank()) {
        Log.e(TAG, "Message createdAt is null or blank, skipping")
        return null
    }

    return Message(
        id = id,
        roomId = roomId,
        senderId = senderId ?: "",
        senderName = sender?.username ?: "Unknown",
        content = content,
        encryptedContent = null,
        encryptionMethod = EncryptionMethod.fromString(encryptionType),
        timestamp = createdAt,
        isOwnMessage = currentUserId != null && !senderId.isNullOrBlank() && senderId == currentUserId
    )
}

/**
 * Convert list of ChatRoomResponse to list of ChatRoom
 */
fun List<ChatRoomResponse>.toDomainList(currentUserId: String? = null): List<ChatRoom> {
    Log.d(TAG, "Converting ${this.size} ChatRoomResponses to domain models")

    return mapNotNull { response ->
        try {
            response.toDomain(currentUserId)
        } catch (e: Exception) {
            Log.e(TAG, "Error mapping room: ${e.message}", e)
            Log.e(TAG, "Failed room data: $response")
            null
        }
    }.also {
        Log.d(TAG, "Successfully converted ${it.size} rooms")
    }
}

/**
 * Convert list of MessageResponse to list of Message
 */
fun List<MessageResponse>.toMessageDomainList(currentUserId: String? = null): List<Message> {
    return mapNotNull {
        try {
            it.toDomain(currentUserId)
        } catch (e: Exception) {
            Log.e(TAG, "Error mapping message: ${e.message}", e)
            null
        }
    }
}