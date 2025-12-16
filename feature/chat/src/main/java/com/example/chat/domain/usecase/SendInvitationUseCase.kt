package com.example.chat.domain.usecase

import com.example.chat.domain.model.Invitation
import com.example.chat.domain.model.Result
import com.example.chat.domain.repository.ChatRepository

class SendInvitationUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(roomId: String, userId: String): Result<Invitation> {
        return repository.sendInvitation(roomId, userId)
    }
}