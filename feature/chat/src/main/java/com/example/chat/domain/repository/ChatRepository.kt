package com.example.chat.domain.repository

import com.example.chat.data.socket.SocketState
import com.example.chat.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    // Socket connection
    fun connectSocket(token: String)
    fun disconnectSocket()
    fun getConnectionState(): Flow<SocketState>
    fun isSocketConnected(): Boolean

    // Room management
    suspend fun getChatRooms(): Result<List<ChatRoom>>
    suspend fun createChatRoom(
        name: String,
        description: String?,
        encryptionMethod: EncryptionMethod?
    ): Result<ChatRoom>
    suspend fun getChatRoom(roomId: String): Result<ChatRoom>

    // Room actions
    fun joinRoom(roomId: String)
    fun leaveRoom(roomId: String)

    // Messaging
    suspend fun getMessages(
        roomId: String,
        limit: Int = 50,
        before: String? = null
    ): Result<List<Message>>

    fun sendMessage(roomId: String, content: String, encryptedContent: String? = null)
    fun observeIncomingMessages(): Flow<Message?>

    // Typing indicators
    fun emitTyping(roomId: String, isTyping: Boolean)
    fun observeTypingEvents(): Flow<Map<String, Boolean>>

    // Member management
    suspend fun addMember(roomId: String, userId: String): Result<Unit>
    suspend fun removeMember(roomId: String, userId: String): Result<Unit>

    // User events
    fun observeUserJoinedEvents(): Flow<Pair<String, String>?>
    fun observeUserLeftEvents(): Flow<Pair<String, String>?>

    // User search
    suspend fun searchUsers(query: String): Result<List<UserSearchResult>>

    // Invitations
    suspend fun sendInvitation(roomId: String, userId: String): Result<Invitation>
    suspend fun getUserInvitations(): Result<List<Invitation>>
    suspend fun respondToInvitation(invitationId: String, accept: Boolean): Result<Unit>

}