package com.example.chat.domain.model




data class Message(
    val id: String,
    val roomId: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val encryptedContent: String?,
    val encryptionMethod: EncryptionMethod?,
    val timestamp: String,
    val isOwnMessage: Boolean = false
)