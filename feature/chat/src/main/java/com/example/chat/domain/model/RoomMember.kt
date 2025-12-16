package com.example.chat.domain.model


data class RoomMember(
    val userId: String,
    val username: String,
    val email: String,
    val joinedAt: String,
    val isOnline: Boolean = false,
    val isTyping: Boolean = false
)