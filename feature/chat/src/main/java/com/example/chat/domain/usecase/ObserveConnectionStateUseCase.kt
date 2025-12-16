package com.example.chat.domain.usecase


import com.example.chat.data.socket.SocketState
import com.example.chat.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class ObserveConnectionStateUseCase(
    private val repository: ChatRepository
) {
    operator fun invoke(): Flow<SocketState> {
        return repository.getConnectionState()
    }
}