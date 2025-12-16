package com.example.chat.domain.model

data class Invitation(
    val id: String,
    val roomId: String,
    val roomName: String,
    val inviterId: String,
    val inviterName: String,
    val inviteeId: String,
    val status: InvitationStatus,
    val createdAt: String
)

enum class InvitationStatus {
    PENDING,
    ACCEPTED,
    DECLINED;

    companion object {
        fun fromString(value: String?): InvitationStatus {
            return when (value?.lowercase()) {
                "pending" -> PENDING
                "accepted" -> ACCEPTED
                "declined" -> DECLINED
                else -> PENDING
            }
        }
    }
}

data class UserSearchResult(
    val id: String,
    val username: String,
    val email: String,
    val isOnline: Boolean = false
)