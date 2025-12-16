package com.example.chat.domain.model



data class ChatRoom(
    val id: String,
    val name: String,
    val description: String?,
    val createdBy: String,
    val createdAt: String,
    val memberCount: Int = 0,
    val lastMessage: Message? = null,
    val unreadCount: Int = 0
)