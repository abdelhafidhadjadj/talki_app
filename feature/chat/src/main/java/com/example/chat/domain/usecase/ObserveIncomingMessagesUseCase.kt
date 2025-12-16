package com.example.chat.domain.usecase


import com.example.chat.domain.model.Message
import com.example.chat.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class ObserveIncomingMessagesUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke(): Flow<Message?> {
        return repository.observeIncomingMessages()
    }
}