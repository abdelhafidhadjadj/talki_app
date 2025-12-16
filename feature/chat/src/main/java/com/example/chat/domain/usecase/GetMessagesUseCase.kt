package com.example.chat.domain.usecase


import com.example.chat.domain.model.Message
import com.example.chat.domain.model.Result
import com.example.chat.domain.repository.ChatRepository

class GetMessagesUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        roomId: String,
        limit: Int = 50,
        before: String? = null
    ): Result<List<Message>> {
        if (roomId.isBlank()) {
            return Result.Error("Room ID cannot be empty")
        }

        return repository.getMessages(roomId, limit, before)
    }
}