package com.example.chat.domain.usecase


import com.example.chat.domain.model.ChatRoom
import com.example.chat.domain.model.Result
import com.example.chat.domain.repository.ChatRepository

class GetChatRoomsUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(): Result<List<ChatRoom>> {
        return repository.getChatRooms()
    }
}