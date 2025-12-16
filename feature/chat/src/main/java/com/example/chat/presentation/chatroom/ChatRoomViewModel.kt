package com.example.chat.presentation.chatroom

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.data.local.TokenManager
import com.example.chat.data.socket.SocketState
import com.example.chat.domain.model.Message
import com.example.chat.domain.model.Result
import com.example.chat.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ChatRoomViewModel(
    private val roomId: String,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val joinRoomUseCase: JoinRoomUseCase,
    private val leaveRoomUseCase: LeaveRoomUseCase,
    private val observeIncomingMessagesUseCase: ObserveIncomingMessagesUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatRoomUiState())
    val uiState: StateFlow<ChatRoomUiState> = _uiState.asStateFlow()

    companion object {
        private const val TAG = "ChatRoomViewModel"
    }

    init {
        Log.d(TAG, "Initializing ChatRoomViewModel for room: $roomId")
        joinRoom()
        loadMessages()
        observeIncomingMessages()
        observeSocketConnection()
    }

    private fun joinRoom() {
        Log.d(TAG, "Calling joinRoomUseCase with roomId: $roomId")
        joinRoomUseCase(roomId)
    }

    private fun observeSocketConnection() {
        viewModelScope.launch {
            observeConnectionStateUseCase().collect { state ->
                _uiState.update { it.copy(socketState = state) }
            }
        }
    }

    private fun loadMessages() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = getMessagesUseCase(roomId)) {
                is Result.Success -> {
                    Log.d(TAG, "Loaded ${result.data.size} messages")
                    _uiState.update {
                        it.copy(
                            messages = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Error loading messages: ${result.message}")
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

    private fun observeIncomingMessages() {
        viewModelScope.launch {
            observeIncomingMessagesUseCase().collect { newMessage ->
                Log.d(TAG, "📨 ViewModel received new message: ${newMessage?.id}")
                if (newMessage != null && newMessage.roomId == roomId) {
                    Log.d(TAG, "✅ Message is for this room, processing...")

                    _uiState.update { state ->
                        // Remove temporary message with same content if exists
                        val messagesWithoutTemp = state.messages.filter { existing ->
                            !(existing.id.startsWith("temp_") &&
                                    existing.content == newMessage.content &&
                                    existing.isOwnMessage)
                        }

                        // Check if real message already exists
                        val messageExists = messagesWithoutTemp.any { it.id == newMessage.id }

                        if (!messageExists) {
                            val updatedMessages = messagesWithoutTemp + newMessage
                            Log.d(TAG, "Total messages now: ${updatedMessages.size}")
                            state.copy(messages = updatedMessages)
                        } else {
                            Log.d(TAG, "Real message already exists, skipping")
                            state.copy(messages = messagesWithoutTemp)
                        }
                    }
                }
            }
        }
    }

    fun onMessageChanged(text: String) {
        _uiState.update { it.copy(messageText = text) }
    }

    fun sendMessage() {
        val message = _uiState.value.messageText.trim()
        if (message.isBlank()) return

        Log.d(TAG, "💬 Sending message: $message")

        viewModelScope.launch {
            // Get current user info
            val userId = tokenManager.getUserId()
            val username = "You" // Or get from token if available

            // Create optimistic message (temporary ID)
            val optimisticMessage = Message(
                id = "temp_${UUID.randomUUID()}", // Temporary ID
                roomId = roomId,
                senderId = userId ?: "",
                senderName = username,
                content = message,
                encryptedContent = null,
                encryptionMethod = null,
                timestamp = java.text.SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    java.util.Locale.US
                ).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }.format(java.util.Date()),
                isOwnMessage = true
            )

            // Add message to UI immediately (optimistic update)
            _uiState.update { state ->
                state.copy(
                    messages = state.messages + optimisticMessage,
                    messageText = "" // Clear input immediately
                )
            }

            // Send message via socket
            sendMessageUseCase(
                roomId = roomId,
                content = message,
                encryptedContent = null
            )

            Log.d(TAG, "✅ Message added optimistically and sent")
        }
    }

    fun refresh() {
        loadMessages()
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "ViewModel cleared, leaving room: $roomId")
        leaveRoomUseCase(roomId)
    }
}

data class ChatRoomUiState(
    val messages: List<Message> = emptyList(),
    val messageText: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val socketState: SocketState = SocketState.Disconnected
)