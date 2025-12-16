package com.example.chat.presentation.invitations

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat.domain.model.Result
import com.example.chat.domain.model.UserSearchResult
import com.example.chat.domain.usecase.SearchUsersUseCase
import com.example.chat.domain.usecase.SendInvitationUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class InviteMembersViewModel(
    private val roomId: String,
    private val searchUsersUseCase: SearchUsersUseCase,
    private val sendInvitationUseCase: SendInvitationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InviteMembersUiState())
    val uiState: StateFlow<InviteMembersUiState> = _uiState.asStateFlow()

    companion object {
        private const val TAG = "InviteMembersViewModel"
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        if (query.length >= 2) {
            searchUsers(query)
        } else {
            _uiState.update { it.copy(searchResults = emptyList()) }
        }
    }

    private fun searchUsers(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }

            when (val result = searchUsersUseCase(query)) {
                is Result.Success -> {
                    Log.d(TAG, "Found ${result.data.size} users")
                    _uiState.update {
                        it.copy(
                            searchResults = result.data,
                            isSearching = false,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Search error: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isSearching = true) }
                }
            }
        }
    }

    fun sendInvitation(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingInvitation = true) }

            when (val result = sendInvitationUseCase(roomId, userId)) {
                is Result.Success -> {
                    Log.d(TAG, "Invitation sent successfully")
                    _uiState.update {
                        it.copy(
                            isSendingInvitation = false,
                            invitationSent = true,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Send invitation error: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isSendingInvitation = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isSendingInvitation = true) }
                }
            }
        }
    }

    fun clearInvitationSent() {
        _uiState.update { it.copy(invitationSent = false) }
    }
}

data class InviteMembersUiState(
    val searchQuery: String = "",
    val searchResults: List<UserSearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val isSendingInvitation: Boolean = false,
    val invitationSent: Boolean = false,
    val error: String? = null
)