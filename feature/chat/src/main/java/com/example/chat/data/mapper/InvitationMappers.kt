package com.example.chat.data.mapper

import com.example.chat.data.remote.model.response.InvitationResponse
import com.example.chat.data.remote.model.response.UserSearchResponse
import com.example.chat.domain.model.Invitation
import com.example.chat.domain.model.InvitationStatus
import com.example.chat.domain.model.UserSearchResult

fun InvitationResponse.toDomain(): Invitation {
    return Invitation(
        id = id,
        roomId = roomId,
        roomName = room?.name ?: "Chat Room",
        inviterId = inviterId,
        inviterName = inviter?.username ?: "Unknown",
        inviteeId = inviteeId,
        status = InvitationStatus.fromString(status),
        createdAt = createdAt
    )
}

fun List<InvitationResponse>.toInvitationDomainList(): List<Invitation> {
    return map { it.toDomain() }
}

fun UserSearchResponse.toDomain(): UserSearchResult {
    return UserSearchResult(
        id = id,
        username = username,
        email = email,
        isOnline = onlineStatus ?: false
    )
}

fun List<UserSearchResponse>.toUserSearchDomainList(): List<UserSearchResult> {
    return map { it.toDomain() }
}