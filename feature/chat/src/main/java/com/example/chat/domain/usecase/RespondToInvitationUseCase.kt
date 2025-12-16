package com.example.chat.domain.usecase

import com.example.chat.domain.model.Result
import com.example.chat.domain.repository.ChatRepository

class RespondToInvitationUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(invitationId: String, accept: Boolean): Result<Unit> {
        return repository.respondToInvitation(invitationId, accept)
    }
}