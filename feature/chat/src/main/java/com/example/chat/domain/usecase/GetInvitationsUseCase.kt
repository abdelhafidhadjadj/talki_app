package com.example.chat.domain.usecase


import com.example.chat.domain.model.Invitation
import com.example.chat.domain.model.Result
import com.example.chat.domain.repository.ChatRepository

class GetInvitationsUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(): Result<List<Invitation>> {
        return repository.getUserInvitations()
    }
}