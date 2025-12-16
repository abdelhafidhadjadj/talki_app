package com.example.chat.domain.usecase


import com.example.chat.domain.repository.ChatRepository

class DisconnectSocketUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke() {
        repository.disconnectSocket()
    }
}