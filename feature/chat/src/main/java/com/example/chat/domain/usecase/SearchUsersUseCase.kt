package com.example.chat.domain.usecase

import com.example.chat.domain.model.UserSearchResult
import com.example.chat.domain.repository.ChatRepository
import com.example.chat.domain.model.Result

class SearchUsersUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(query: String): Result<List<UserSearchResult>> {
        if (query.isBlank() || query.length < 2) {
            return Result.Error("Search query must be at least 2 characters")
        }
        return repository.searchUsers(query)
    }
}