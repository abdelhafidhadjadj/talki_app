package com.example.chat.presentation.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.data.local.TokenManager
import com.example.chat.data.socket.SocketState
import com.example.chat.domain.model.ChatRoom
import com.example.chat.domain.model.EncryptionMethod
import com.example.chat.domain.model.Result
import com.example.chat.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RoomListViewModel(
    private val getChatRoomsUseCase: GetChatRoomsUseCase,
    private val createChatRoomUseCase: CreateChatRoomUseCase,
    private val connectSocketUseCase: ConnectSocketUseCase,
    private val disconnectSocketUseCase: DisconnectSocketUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoomListUiState())
    val uiState: StateFlow<RoomListUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        observeSocketConnection()
        initializeSocket()
    }

    /**
     * Initialize socket connection with auth token from TokenManager
     */
    private fun initializeSocket() {
        viewModelScope.launch {
            tokenManager.accessToken.collect { token ->
                if (token != null) {
                    connectSocketUseCase(token)
                    // Load rooms after socket connection
                    loadChatRooms()
                }
            }
        }
    }

    /**
     * Observe socket connection state
     */
    private fun observeSocketConnection() {
        viewModelScope.launch {
            observeConnectionStateUseCase().collect { state ->
                _uiState.update { it.copy(socketState = state) }
            }
        }
    }

    /**
     * Load chat rooms
     */
    fun loadChatRooms() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getChatRoomsUseCase()) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            rooms = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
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

    /**
     * Show create room dialog
     */
    fun showCreateRoomDialog() {
        _uiState.update { it.copy(showCreateRoomDialog = true) }
    }

    /**
     * Hide create room dialog
     */
    fun hideCreateRoomDialog() {
        _uiState.update {
            it.copy(
                showCreateRoomDialog = false,
                createRoomName = "",
                createRoomDescription = "",
                createRoomEncryption = null,
                createRoomError = null,
                // Reset encryption params to defaults
                caesarShift = 3,
                vigenereKey = "SECRET",
                transpositionRails = 3
            )
        }
    }

    /**
     * Update room name input
     */
    fun onRoomNameChanged(name: String) {
        _uiState.update {
            it.copy(
                createRoomName = name,
                createRoomError = null
            )
        }
    }

    /**
     * Update room description input
     */
    fun onRoomDescriptionChanged(description: String) {
        _uiState.update {
            it.copy(
                createRoomDescription = description,
                createRoomError = null
            )
        }
    }

    /**
     * Update encryption method selection
     */
    fun onEncryptionMethodChanged(method: EncryptionMethod?) {
        _uiState.update {
            it.copy(
                createRoomEncryption = method,
                createRoomError = null
            )
        }
    }

    /**
     * Update Caesar cipher shift parameter
     */
    fun onCaesarShiftChanged(shift: Int) {
        _uiState.update {
            it.copy(
                caesarShift = shift,
                createRoomError = null
            )
        }
    }

    /**
     * Update Vigenère cipher key parameter
     */
    fun onVigenereKeyChanged(key: String) {
        _uiState.update {
            it.copy(
                vigenereKey = key.uppercase(),
                createRoomError = null
            )
        }
    }

    /**
     * Update Transposition cipher rails parameter
     */
    fun onTranspositionRailsChanged(rails: Int) {
        _uiState.update {
            it.copy(
                transpositionRails = rails,
                createRoomError = null
            )
        }
    }

    /**
     * Create new chat room
     */
    fun createRoom() {
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingRoom = true, createRoomError = null) }

            when (val result = createChatRoomUseCase(
                name = state.createRoomName,
                description = state.createRoomDescription.takeIf { it.isNotBlank() },
                encryptionMethod = state.createRoomEncryption,
                caesarShift = state.caesarShift,
                vigenereKey = state.vigenereKey,
                transpositionRails = state.transpositionRails
            )) {
                is Result.Success -> {
                    // Room created successfully
                    _uiState.update {
                        it.copy(
                            isCreatingRoom = false,
                            showCreateRoomDialog = false,
                            createRoomName = "",
                            createRoomDescription = "",
                            createRoomEncryption = null,
                            createRoomError = null,
                            // Reset encryption params
                            caesarShift = 3,
                            vigenereKey = "SECRET",
                            transpositionRails = 3
                        )
                    }

                    // Reload rooms to show the new one
                    loadChatRooms()

                    // Navigate to the new room
                //    _navigationEvent.emit(NavigationEvent.NavigateToRoom(result.data.id))
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isCreatingRoom = false,
                            createRoomError = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isCreatingRoom = true) }
                }
            }
        }
    }

    /**
     * Navigate to room chat
     */
    fun onRoomClicked(roomId: String, roomName: String) {
        viewModelScope.launch {
            _navigationEvent.emit(NavigationEvent.NavigateToRoom(roomId, roomName))
        }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Refresh rooms manually
     */
    fun refresh() {
        loadChatRooms()
    }

    /**
     * Disconnect socket when ViewModel is cleared
     */
    override fun onCleared() {
        super.onCleared()
        disconnectSocketUseCase()
    }
}

/**
 * UI State for room list screen
 */
data class RoomListUiState(
    val rooms: List<ChatRoom> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val socketState: SocketState = SocketState.Disconnected,

    // Create room dialog state
    val showCreateRoomDialog: Boolean = false,
    val createRoomName: String = "",
    val createRoomDescription: String = "",
    val createRoomEncryption: EncryptionMethod? = null,
    val isCreatingRoom: Boolean = false,
    val createRoomError: String? = null,

    // Encryption parameters
    val caesarShift: Int = 3,
    val vigenereKey: String = "SECRET",
    val transpositionRails: Int = 3
)

/**
 * Navigation events
 */
sealed class NavigationEvent {
    data class NavigateToRoom(val roomId: String, val roomName: String) : NavigationEvent()
}