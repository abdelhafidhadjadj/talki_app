package com.example.chat.domain.usecase


import com.example.chat.domain.repository.ChatRepository

class JoinRoomUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke(roomId: String) {
        if (roomId.isBlank()) return
        repository.joinRoom(roomId)
    }
}