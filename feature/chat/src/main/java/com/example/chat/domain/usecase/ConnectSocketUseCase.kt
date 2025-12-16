package com.example.chat.domain.usecase


import com.example.chat.domain.repository.ChatRepository

class ConnectSocketUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke(token: String) {
        repository.connectSocket(token)
    }
}