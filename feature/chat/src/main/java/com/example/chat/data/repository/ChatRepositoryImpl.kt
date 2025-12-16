package com.example.chat.data.repository

import android.util.Log
import com.example.auth.data.local.TokenManager
import com.example.chat.data.mapper.*
import com.example.chat.data.remote.api.ChatApiService
import com.example.chat.data.remote.model.request.CreateRoomRequest
import com.example.chat.data.remote.model.request.RespondInvitationRequest
import com.example.chat.data.remote.model.request.SendInvitationRequest
import com.example.chat.data.socket.SocketManager
import com.example.chat.data.socket.SocketState
import com.example.chat.domain.model.*
import com.example.chat.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepositoryImpl(
    private val apiService: ChatApiService,
    private val socketManager: SocketManager,
    private val tokenManager: TokenManager
) : ChatRepository {

    private suspend fun getCurrentUserId(): String? = tokenManager.getUserId()

    companion object {
        private const val TAG = "ChatRepositoryImpl"
    }

    // ========== Socket Connection ==========

    override fun connectSocket(token: String) {
        socketManager.connect(token)
    }

    override fun disconnectSocket() {
        socketManager.disconnect()
    }

    override fun getConnectionState(): Flow<SocketState> {
        return socketManager.connectionState
    }

    override fun isSocketConnected(): Boolean {
        return socketManager.isConnected()
    }

    // ========== Room Management ==========

    override suspend fun getChatRooms(): Result<List<ChatRoom>> {
        return try {
            Log.d(TAG, "Fetching chat rooms...")
            val response = apiService.getUserRooms()

            Log.d(TAG, "Response code: ${response.code()}")

            if (response.isSuccessful) {
                val apiResponse = response.body()
                Log.d(TAG, "API Response: success=${apiResponse?.success}, message=${apiResponse?.message}")
                Log.d(TAG, "Rooms count: ${apiResponse?.data?.rooms?.size}")

                if (apiResponse?.success == true && apiResponse.data != null) {
                    val rooms = apiResponse.data.rooms.toDomainList(getCurrentUserId())
                    Log.d(TAG, "Mapped ${rooms.size} rooms successfully")
                    Result.Success(rooms)
                } else {
                    val errorMessage = apiResponse?.message ?: "Failed to fetch chat rooms"
                    Log.e(TAG, "Get rooms error: $errorMessage")
                    Result.Error(errorMessage)
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "Get rooms HTTP error: ${response.code()}, body: $errorBody")
                Result.Error(errorBody ?: "Failed to fetch chat rooms")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get rooms exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    override suspend fun createChatRoom(
        name: String,
        description: String?,
        encryptionMethod: EncryptionMethod?
    ): Result<ChatRoom> {
        return try {
            val request = CreateRoomRequest(
                name = name,
                description = description,
                roomType = "group", // Group chat
                avatarUrl = null
            )

            val response = apiService.createChatRoom(request)

            if (response.isSuccessful && response.body()?.success == true) {
                val room = response.body()?.data?.room?.toDomain(getCurrentUserId())
                if (room != null) {
                    Result.Success(room)
                } else {
                    Result.Error("Failed to parse created room")
                }
            } else {
                val errorMessage = response.body()?.message
                    ?: response.errorBody()?.string()
                    ?: "Failed to create room"
                Log.e(TAG, "Create room error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Create room exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    override suspend fun getChatRoom(roomId: String): Result<ChatRoom> {
        return try {
            Log.d(TAG, "Fetching chat room details: $roomId")
            val response = apiService.getRoomDetails(roomId)

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    val room = apiResponse.data.room.toDomain(getCurrentUserId())
                    if (room != null) {
                        Result.Success(room)
                    } else {
                        Result.Error("Failed to parse room")
                    }
                } else {
                    val errorMessage = apiResponse?.message ?: "Failed to fetch room"
                    Log.e(TAG, "Get room error: $errorMessage")
                    Result.Error(errorMessage)
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "Get room HTTP error: ${response.code()}, body: $errorBody")
                Result.Error(errorBody ?: "Failed to fetch room")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get room exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    // ========== Room Actions ==========

    override fun joinRoom(roomId: String) {
        socketManager.joinRoom(roomId)
    }

    override fun leaveRoom(roomId: String) {
        socketManager.leaveRoom(roomId)
    }

    // ========== Messaging ==========

    override suspend fun getMessages(
        roomId: String,
        limit: Int,
        before: String?
    ): Result<List<Message>> {
        return try {
            val response = apiService.getMessages(roomId, limit, before)

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    val messages = apiResponse.data.messages.toMessageDomainList(getCurrentUserId())
                    Result.Success(messages)
                } else {
                    val errorMessage = apiResponse?.message ?: "Failed to fetch messages"
                    Log.e(TAG, "Get messages error: $errorMessage")
                    Result.Error(errorMessage)
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch messages"
                Log.e(TAG, "Get messages error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get messages exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    override fun sendMessage(roomId: String, content: String, encryptedContent: String?) {
        socketManager.sendMessage(roomId, content)
    }

    override fun observeIncomingMessages(): Flow<Message?> {
        return socketManager.incomingMessages.map { messageResponse ->
            messageResponse?.toDomain(getCurrentUserId())
        }
    }

    // ========== Typing Indicators ==========

    override fun emitTyping(roomId: String, isTyping: Boolean) {
        if (isTyping) {
            socketManager.startTyping(roomId)
        } else {
            socketManager.stopTyping(roomId)
        }
    }

    override fun observeTypingEvents(): Flow<Map<String, Boolean>> {
        return socketManager.typingEvents.map { event ->
            if (event != null) {
                mapOf(event.userId to event.isTyping)
            } else {
                emptyMap()
            }
        }
    }

    // ========== Member Management ==========

    override suspend fun addMember(roomId: String, userId: String): Result<Unit> {
        return try {
            val response = apiService.addMember(roomId, mapOf("user_id" to userId))

            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to add member"
                Log.e(TAG, "Add member error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Add member exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    override suspend fun removeMember(roomId: String, userId: String): Result<Unit> {
        return try {
            val response = apiService.removeMember(roomId, userId)

            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to remove member"
                Log.e(TAG, "Remove member error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Remove member exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    // ========== User Events ==========

    override fun observeUserJoinedEvents(): Flow<Pair<String, String>?> {
        return socketManager.userJoinedEvents.map { event ->
            event?.let { it.roomId to it.userId }
        }
    }

    override fun observeUserLeftEvents(): Flow<Pair<String, String>?> {
        return socketManager.userLeftEvents.map { event ->
            event?.let { it.roomId to it.userId }
        }
    }


    // ========== User Search ==========

    override suspend fun searchUsers(query: String): Result<List<UserSearchResult>> {
        return try {
            val response = apiService.searchUsers(query)

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    val users = apiResponse.data.users.toUserSearchDomainList()
                    Result.Success(users)
                } else {
                    val errorMessage = apiResponse?.message ?: "Failed to search users"
                    Log.e(TAG, "Search users error: $errorMessage")
                    Result.Error(errorMessage)
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to search users"
                Log.e(TAG, "Search users error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Search users exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

// ========== Invitations ==========

    override suspend fun sendInvitation(roomId: String, userId: String): Result<Invitation> {
        return try {
            val request = SendInvitationRequest(userId = userId)
            val response = apiService.sendInvitation(roomId, request)

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    val invitation = apiResponse.data.invitation.toDomain()
                    Result.Success(invitation)
                } else {
                    val errorMessage = apiResponse?.message ?: "Failed to send invitation"
                    Log.e(TAG, "Send invitation error: $errorMessage")
                    Result.Error(errorMessage)
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to send invitation"
                Log.e(TAG, "Send invitation error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Send invitation exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    override suspend fun getUserInvitations(): Result<List<Invitation>> {
        return try {
            val response = apiService.getUserInvitations()

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    val invitations = apiResponse.data.invitations.toInvitationDomainList()
                    Result.Success(invitations)
                } else {
                    val errorMessage = apiResponse?.message ?: "Failed to get invitations"
                    Log.e(TAG, "Get invitations error: $errorMessage")
                    Result.Error(errorMessage)
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to get invitations"
                Log.e(TAG, "Get invitations error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get invitations exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }

    override suspend fun respondToInvitation(
        invitationId: String,
        accept: Boolean
    ): Result<Unit> {
        return try {
            val request = RespondInvitationRequest(
                status = if (accept) "accepted" else "declined"
            )
            val response = apiService.respondToInvitation(invitationId, request)

            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to respond to invitation"
                Log.e(TAG, "Respond invitation error: $errorMessage")
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Respond invitation exception", e)
            Result.Error(e.message ?: "Unknown error", e)
        }
    }
}