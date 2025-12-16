package com.example.chat.domain.usecase

import com.example.chat.domain.model.ChatRoom
import com.example.chat.domain.model.EncryptionMethod
import com.example.chat.domain.model.Result
import com.example.chat.domain.repository.ChatRepository

class CreateChatRoomUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        name: String,
        description: String?,
        encryptionMethod: EncryptionMethod?,
        caesarShift: Int = 3,
        vigenereKey: String = "SECRET",
        transpositionRails: Int = 3
    ): Result<ChatRoom> {
        // Validate input
        if (name.isBlank()) {
            return Result.Error("Room name cannot be empty")
        }

        if (name.length < 3) {
            return Result.Error("Room name must be at least 3 characters")
        }

        if (name.length > 50) {
            return Result.Error("Room name must be less than 50 characters")
        }

        if (description != null && description.length > 200) {
            return Result.Error("Description must be less than 200 characters")
        }

        // For now, we're just passing the encryption method
        // The encryption params (caesarShift, vigenereKey, etc.) will be stored
        // in user preferences and used when encrypting messages

        return repository.createChatRoom(name, description, encryptionMethod)
    }
}