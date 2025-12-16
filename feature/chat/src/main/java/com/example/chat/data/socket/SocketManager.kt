package com.example.chat.data.socket

import android.util.Log
import com.example.chat.data.remote.model.response.MessageResponse
import com.example.chat.data.remote.model.response.ReadStatusResponse
import com.example.chat.data.remote.model.response.UserResponse
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.net.URISyntaxException

class SocketManager(
    private val serverUrl: String = "http://192.168.100.12:3000" // Changed from ws:// to http://
) {
    private var socket: Socket? = null

    private val _connectionState = MutableStateFlow<SocketState>(SocketState.Disconnected)
    val connectionState: StateFlow<SocketState> = _connectionState.asStateFlow()

    private val _incomingMessages = MutableStateFlow<MessageResponse?>(null)
    val incomingMessages: StateFlow<MessageResponse?> = _incomingMessages.asStateFlow()

    private val _typingEvents = MutableStateFlow<TypingEvent?>(null)
    val typingEvents: StateFlow<TypingEvent?> = _typingEvents.asStateFlow()

    private val _userJoinedEvents = MutableStateFlow<UserEvent?>(null)
    val userJoinedEvents: StateFlow<UserEvent?> = _userJoinedEvents.asStateFlow()

    private val _userLeftEvents = MutableStateFlow<UserEvent?>(null)
    val userLeftEvents: StateFlow<UserEvent?> = _userLeftEvents.asStateFlow()

    private val _messageReadEvents = MutableStateFlow<MessageReadEvent?>(null)
    val messageReadEvents: StateFlow<MessageReadEvent?> = _messageReadEvents.asStateFlow()

    companion object {
        private const val TAG = "SocketManager"

        // Socket events
        private const val EVENT_AUTHENTICATE = "authenticate"
        private const val EVENT_AUTHENTICATED = "authenticated"
        private const val EVENT_JOIN_ROOM = "join_room"
        private const val EVENT_LEAVE_ROOM = "leave_room"
        private const val EVENT_SEND_MESSAGE = "send_message"
        private const val EVENT_NEW_MESSAGE = "new_message"
        private const val EVENT_MESSAGE_SENT = "message_sent"
        private const val EVENT_TYPING_START = "typing_start"
        private const val EVENT_TYPING_STOP = "typing_stop"
        private const val EVENT_USER_TYPING = "user_typing"
        private const val EVENT_MESSAGE_READ = "message_read"
        private const val EVENT_MESSAGE_DELIVERED = "message_delivered"
        private const val EVENT_USER_JOINED = "user_joined"
        private const val EVENT_USER_LEFT = "user_left"
        private const val EVENT_USER_ONLINE = "user_online"
        private const val EVENT_USER_OFFLINE = "user_offline"
        private const val EVENT_ROOM_UPDATED = "room_updated"
        private const val EVENT_ERROR = "error"
    }

    /**
     * Initialize socket connection
     */
    fun connect(token: String) {
        try {
            if (socket?.connected() == true) {
                Log.d(TAG, "Socket already connected")
                _connectionState.value = SocketState.Connected
                return
            }

            Log.d(TAG, "Attempting to connect to: $serverUrl")
            Log.d(TAG, "Token: ${token.take(20)}...")

            val options = IO.Options().apply {
                transports = arrayOf("websocket", "polling") // Try both transports
                reconnection = true
                reconnectionAttempts = 3
                reconnectionDelay = 1000
                reconnectionDelayMax = 5000
                timeout = 10000
                forceNew = false

                // Try multiple auth methods
                auth = mapOf("token" to token)
                query = "token=$token"
                extraHeaders = mapOf(
                    "Authorization" to listOf("Bearer $token")
                )
            }

            socket = IO.socket(serverUrl, options)

            setupEventListeners()

            // Connect events
            socket?.on(Socket.EVENT_CONNECT) {
                Log.d(TAG, "✅ Socket connected successfully! ID: ${socket?.id()}")
                _connectionState.value = SocketState.Connecting

                // Try to authenticate
                authenticate(token)
            }

            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                val error = args.firstOrNull()
                Log.e(TAG, "❌ Connection error: $error")
                _connectionState.value = SocketState.Error("Connection failed: $error")
            }

            socket?.on(Socket.EVENT_DISCONNECT) { args ->
                val reason = args.firstOrNull()
                Log.d(TAG, "🔌 Socket disconnected. Reason: $reason")
                _connectionState.value = SocketState.Disconnected
            }

            socket?.on("reconnect") { args ->
                Log.d(TAG, "🔄 Socket reconnected. Attempt: ${args.firstOrNull()}")
            }

            socket?.connect()

        } catch (e: URISyntaxException) {
            Log.e(TAG, "Invalid server URL: $serverUrl", e)
            _connectionState.value = SocketState.Error("Invalid server URL")
        } catch (e: Exception) {
            Log.e(TAG, "Connection error", e)
            _connectionState.value = SocketState.Error(e.message ?: "Unknown error")
        }
    }

    /**
     * Authenticate with JWT token
     */
    private fun authenticate(token: String) {
        try {
            Log.d(TAG, "🔐 Sending authenticate event...")

            val authData = JSONObject().apply {
                put("token", token)
            }

            socket?.emit(EVENT_AUTHENTICATE, authData)
            Log.d(TAG, "Authenticate event sent")
        } catch (e: Exception) {
            Log.e(TAG, "Error sending authenticate", e)
        }
    }

    /**
     * Setup all socket event listeners
     */
    private fun setupEventListeners() {
        socket?.apply {
            // Authentication
            on(EVENT_AUTHENTICATED) { args ->
                val data = args.firstOrNull()
                Log.d(TAG, "✅ Socket authenticated: $data")
                _connectionState.value = SocketState.Connected
            }

            // Message events
            on(EVENT_NEW_MESSAGE, onNewMessage)
            on(EVENT_MESSAGE_SENT, onMessageSent)
            on(EVENT_MESSAGE_READ, onMessageRead)
            on(EVENT_MESSAGE_DELIVERED, onMessageDelivered)

            // Typing events
            on(EVENT_USER_TYPING, onUserTyping)

            // Room events
            on(EVENT_USER_JOINED, onUserJoined)
            on(EVENT_USER_LEFT, onUserLeft)
            on(EVENT_ROOM_UPDATED, onRoomUpdated)

            // User status events
            on(EVENT_USER_ONLINE, onUserOnline)
            on(EVENT_USER_OFFLINE, onUserOffline)

            // Error
            on(EVENT_ERROR) { args ->
                val error = args.firstOrNull()?.toString() ?: "Unknown error"
                Log.e(TAG, "❌ Socket error: $error")
                _connectionState.value = SocketState.Error(error)
            }
        }
    }

    /**
     * Event listeners
     */
    private val onNewMessage = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            Log.d(TAG, "📨 Raw message data: $data")
            data?.let {
                val message = parseMessage(it)
                Log.d(TAG, "💬 New message parsed: ${message.content}")
                _incomingMessages.value = message
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing new message", e)
        }
    }

    private val onMessageSent = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            Log.d(TAG, "✅ Message sent confirmation: $data")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message sent", e)
        }
    }

    private val onUserTyping = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            data?.let {
                val event = TypingEvent(
                    roomId = it.getString("roomId"),
                    userId = it.getString("userId"),
                    username = it.optString("username"),
                    isTyping = it.getBoolean("isTyping")
                )
                _typingEvents.value = event
                Log.d(TAG, "⌨️ Typing event: ${event.username} is ${if (event.isTyping) "typing" else "stopped"}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing typing event", e)
        }
    }

    private val onUserJoined = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            data?.let {
                val event = UserEvent(
                    roomId = it.getString("roomId"),
                    userId = it.getString("userId"),
                    username = it.optString("username")
                )
                _userJoinedEvents.value = event
                Log.d(TAG, "👤 User joined: ${event.username}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user joined event", e)
        }
    }

    private val onUserLeft = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            data?.let {
                val event = UserEvent(
                    roomId = it.getString("roomId"),
                    userId = it.getString("userId"),
                    username = it.optString("username")
                )
                _userLeftEvents.value = event
                Log.d(TAG, "👋 User left: ${event.username}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user left event", e)
        }
    }

    private val onMessageRead = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            data?.let {
                val event = MessageReadEvent(
                    messageId = it.getString("messageId"),
                    roomId = it.getString("roomId"),
                    userId = it.getString("userId"),
                    readAt = it.getString("readAt")
                )
                _messageReadEvents.value = event
                Log.d(TAG, "✓✓ Message read: ${event.messageId}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message read event", e)
        }
    }

    private val onMessageDelivered = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            Log.d(TAG, "✓ Message delivered: $data")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message delivered", e)
        }
    }

    private val onRoomUpdated = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            Log.d(TAG, "🔄 Room updated: $data")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing room updated", e)
        }
    }

    private val onUserOnline = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            Log.d(TAG, "🟢 User online: $data")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user online", e)
        }
    }

    private val onUserOffline = Emitter.Listener { args ->
        try {
            val data = args.firstOrNull() as? JSONObject
            Log.d(TAG, "⚫ User offline: $data")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user offline", e)
        }
    }

    /**
     * Parse message from JSONObject to match backend response format
     */
    private fun parseMessage(json: JSONObject): MessageResponse {
        // Backend sends: messageId, roomId, senderId, content, messageType, encryptionType, timestamp, sender
        val sender = json.optJSONObject("sender")?.let {
            UserResponse(
                id = it.getString("id"),
                username = it.getString("username"),
                email = it.getString("email")
            )
        }

        return MessageResponse(
            id = json.optString("messageId", json.optString("id")),
            roomId = json.getString("roomId"),
            senderId = json.optString("senderId"),
            content = json.getString("content"),
            messageType = json.optString("messageType", "text"),
            encryptionType = json.optString("encryptionType"),
            encryptionMetadata = json.opt("encryptionMetadata"),
            fileUrl = null,
            fileName = null,
            fileSize = null,
            replyTo = null,
            createdAt = json.optString("timestamp", json.optString("created_at")),
            updatedAt = null,
            deletedAt = null,
            sender = sender,
            readStatus = null
        )
    }

    /**
     * Join a chat room
     */
    /**
     * Join a chat room
     */
    fun joinRoom(roomId: String) {
        if (!isConnected()) {
            Log.w(TAG, "Cannot join room: socket not connected")
            return
        }

        try {
            val data = JSONObject().apply {
                put("roomId", roomId) // Make sure the key matches backend expectation
            }

            Log.d(TAG, "📥 Attempting to join room: $roomId")
            Log.d(TAG, "Sending data: $data")

            socket?.emit(EVENT_JOIN_ROOM, data)

            Log.d(TAG, "✅ Join room event emitted")
        } catch (e: Exception) {
            Log.e(TAG, "Error joining room", e)
        }
    }

    /**
     * Leave a chat room
     */
    fun leaveRoom(roomId: String) {
        if (!isConnected()) {
            Log.w(TAG, "Cannot leave room: socket not connected")
            return
        }

        try {
            val data = JSONObject().apply {
                put("roomId", roomId)
            }

            Log.d(TAG, "📤 Attempting to leave room: $roomId")
            Log.d(TAG, "Sending data: $data")

            socket?.emit(EVENT_LEAVE_ROOM, data)

            Log.d(TAG, "✅ Leave room event emitted")
        } catch (e: Exception) {
            Log.e(TAG, "Error leaving room", e)
        }
    }



    /**
     * Send a message to a room
     */
    fun sendMessage(
        roomId: String,
        content: String,
        messageType: String = "text",
        encryptionType: String? = null,
        encryptionMetadata: Any? = null,
        replyTo: String? = null
    ) {
        if (!isConnected()) {
            Log.w(TAG, "Cannot send message: socket not connected")
            return
        }

        val data = JSONObject().apply {
            put("roomId", roomId)
            put("content", content)
            put("message_type", messageType)
            encryptionType?.let { put("encryption_type", it) }
            encryptionMetadata?.let { put("encryption_metadata", it) }
            replyTo?.let { put("reply_to", it) }
        }

        socket?.emit(EVENT_SEND_MESSAGE, data)
        Log.d(TAG, "💬 Sending message to room $roomId: ${content.take(50)}")
    }

    /**
     * Emit typing start indicator
     */
    fun startTyping(roomId: String) {
        if (!isConnected()) return

        val data = JSONObject().apply {
            put("roomId", roomId)
        }

        socket?.emit(EVENT_TYPING_START, data)
    }

    /**
     * Emit typing stop indicator
     */
    fun stopTyping(roomId: String) {
        if (!isConnected()) return

        val data = JSONObject().apply {
            put("roomId", roomId)
        }

        socket?.emit(EVENT_TYPING_STOP, data)
    }

    /**
     * Mark message as read
     */
    fun markMessageAsRead(messageId: String, roomId: String) {
        if (!isConnected()) return

        val data = JSONObject().apply {
            put("messageId", messageId)
            put("roomId", roomId)
        }

        socket?.emit(EVENT_MESSAGE_READ, data)
    }

    /**
     * Check connection status
     */
    fun isConnected(): Boolean = socket?.connected() == true

    /**
     * Disconnect socket
     */
    fun disconnect() {
        socket?.apply {
            off() // Remove all listeners
            disconnect()
        }
        socket = null
        _connectionState.value = SocketState.Disconnected
        Log.d(TAG, "🔌 Socket disconnected")
    }
}

// ... rest of the classes remain the same
/**
 * Socket connection states
 */
sealed class SocketState {
    data object Disconnected : SocketState()
    data object Connecting : SocketState()
    data object Connected : SocketState()
    data class Error(val message: String) : SocketState()
}

/**
 * Typing event data
 */
data class TypingEvent(
    val roomId: String,
    val userId: String,
    val username: String?,
    val isTyping: Boolean
)

/**
 * User join/leave event data
 */
data class UserEvent(
    val roomId: String,
    val userId: String,
    val username: String?
)

/**
 * Message read event
 */
data class MessageReadEvent(
    val messageId: String,
    val roomId: String,
    val userId: String,
    val readAt: String
)