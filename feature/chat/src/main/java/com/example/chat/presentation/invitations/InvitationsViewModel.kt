package com.example.chat.presentation.invitations

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chat.domain.model.Invitation
import com.example.chat.domain.model.InvitationStatus
import com.example.chat.domain.model.Result
import com.example.chat.domain.usecase.GetInvitationsUseCase
import com.example.chat.domain.usecase.RespondToInvitationUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class InvitationsViewModel(
    private val getInvitationsUseCase: GetInvitationsUseCase,
    private val respondToInvitationUseCase: RespondToInvitationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvitationsUiState())
    val uiState: StateFlow<InvitationsUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    companion object {
        private const val TAG = "InvitationsViewModel"
    }

    init {
        loadInvitations()
    }

    fun loadInvitations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = getInvitationsUseCase()) {
                is Result.Success -> {
                    Log.d(TAG, "Loaded ${result.data.size} invitations")
                    val pending = result.data.filter { it.status == InvitationStatus.PENDING }
                    _uiState.update {
                        it.copy(
                            invitations = pending,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Load invitations error: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun acceptInvitation(invitation: Invitation) {
        respondToInvitation(invitation.id, invitation.roomId, accept = true)
    }

    fun declineInvitation(invitation: Invitation) {
        respondToInvitation(invitation.id, invitation.roomId, accept = false)
    }

    private fun respondToInvitation(invitationId: String, roomId: String, accept: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isResponding = true) }

            when (val result = respondToInvitationUseCase(invitationId, accept)) {
                is Result.Success -> {
                    Log.d(TAG, "Invitation ${if (accept) "accepted" else "declined"}")

                    // Remove invitation from list
                    _uiState.update {
                        it.copy(
                            invitations = it.invitations.filter { inv -> inv.id != invitationId },
                            isResponding = false,
                            error = null
                        )
                    }

                    // Navigate to room if accepted
                    if (accept) {
                        _navigationEvent.emit(NavigationEvent.NavigateToRoom(roomId))
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Respond invitation error: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isResponding = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isResponding = true) }
                }
            }
        }
    }
}

data class InvitationsUiState(
    val invitations: List<Invitation> = emptyList(),
    val isLoading: Boolean = false,
    val isResponding: Boolean = false,
    val error: String? = null
)

sealed class NavigationEvent {
    data class NavigateToRoom(val roomId: String) : NavigationEvent()
}