package com.example.chat.domain.usecase


import com.example.chat.domain.repository.ChatRepository

class SendMessageUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke(
        roomId: String,
        content: String,
        encryptedContent: String? = null
    ) {
        if (roomId.isBlank() || content.isBlank()) {
            return
        }

        repository.sendMessage(roomId, content, encryptedContent)
    }
}