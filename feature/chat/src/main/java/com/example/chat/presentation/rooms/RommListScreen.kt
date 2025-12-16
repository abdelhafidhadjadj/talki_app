package com.example.chat.presentation.rooms

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chat.data.socket.SocketState
import com.example.chat.domain.model.ChatRoom
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomListScreen(
    viewModel: RoomListViewModel = koinViewModel(),
    onRoomClick: (String, String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Handle navigation events
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is NavigationEvent.NavigateToRoom -> {
                    onRoomClick(event.roomId, event.roomName)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat Rooms") },
                actions = {
                    // Refresh button
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }

                    // Socket connection indicator
                    SocketConnectionIndicator(state = uiState.socketState)
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showCreateRoomDialog() },
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Room")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.rooms.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null && uiState.rooms.isEmpty() -> {
                    ErrorView(
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.loadChatRooms() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.rooms.isEmpty() -> {
                    EmptyRoomsView(
                        onCreateRoom = { viewModel.showCreateRoomDialog() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    RoomList(
                        rooms = uiState.rooms,
                        onRoomClick = { room -> viewModel.onRoomClicked(room.id, room.name) }
                    )
                }
            }
        }

        // Create room dialog
        if (uiState.showCreateRoomDialog) {
            CreateRoomDialog(
                roomName = uiState.createRoomName,
                roomDescription = uiState.createRoomDescription,
                selectedEncryption = uiState.createRoomEncryption,
                caesarShift = uiState.caesarShift,
                vigenereKey = uiState.vigenereKey,
                transpositionRails = uiState.transpositionRails,
                error = uiState.createRoomError,
                isLoading = uiState.isCreatingRoom,
                onRoomNameChange = { viewModel.onRoomNameChanged(it) },
                onRoomDescriptionChange = { viewModel.onRoomDescriptionChanged(it) },
                onEncryptionChange = { viewModel.onEncryptionMethodChanged(it) },
                onCaesarShiftChange = { viewModel.onCaesarShiftChanged(it) },
                onVigenereKeyChange = { viewModel.onVigenereKeyChanged(it) },
                onTranspositionRailsChange = { viewModel.onTranspositionRailsChanged(it) },
                onDismiss = { viewModel.hideCreateRoomDialog() },
                onCreate = { viewModel.createRoom() }
            )
        }
    }
}

@Composable
fun RoomList(
    rooms: List<ChatRoom>,
    onRoomClick: (ChatRoom) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(rooms, key = { it.id }) { room ->
            RoomItem(
                room = room,
                onClick = { onRoomClick(room) }
            )
        }
    }
}

@Composable
fun RoomItem(
    room: ChatRoom,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Circle with first letter
            RoomAvatar(
                roomName = room.name,
                size = 48.dp
            )

            // Room details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (room.unreadCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = if (room.unreadCount > 99) "99+" else room.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                if (room.description != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = room.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (room.lastMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${room.lastMessage.senderName}: ${room.lastMessage.content}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${room.memberCount} ${if (room.memberCount == 1) "member" else "members"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = formatTimestamp(room.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RoomAvatar(
    roomName: String,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val firstLetter = roomName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val backgroundColor = getColorForString(roomName)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = firstLetter,
            color = Color.White,
            fontSize = (size.value / 2).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

// Generate consistent color based on string
private fun getColorForString(text: String): Color {
    val colors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFFD32F2F), // Red
        Color(0xFF388E3C), // Green
        Color(0xFFF57C00), // Orange
        Color(0xFF7B1FA2), // Purple
        Color(0xFF0097A7), // Cyan
        Color(0xFFC2185B), // Pink
        Color(0xFF5D4037), // Brown
        Color(0xFF455A64), // Blue Grey
        Color(0xFF00796B), // Teal
    )

    val hash = abs(text.hashCode())
    return colors[hash % colors.size]
}

@Composable
fun EmptyRoomsView(
    onCreateRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No Chat Rooms",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Create your first chat room to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onCreateRoom) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Room")
        }
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
fun SocketConnectionIndicator(state: SocketState) {
    val (text, color) = when (state) {
        is SocketState.Connected -> "Connected" to MaterialTheme.colorScheme.primary
        is SocketState.Connecting -> "Connecting..." to MaterialTheme.colorScheme.tertiary
        is SocketState.Disconnected -> "Offline" to MaterialTheme.colorScheme.error
        is SocketState.Error -> "Error" to MaterialTheme.colorScheme.error
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 16.dp)
    ) {
        Surface(
            modifier = Modifier.size(8.dp),
            shape = CircleShape,
            color = color
        ) {}
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

private fun formatTimestamp(timestamp: String): String {
    return try {
        val date = timestamp.split("T").firstOrNull()?.split("-")
        if (date != null && date.size == 3) {
            "${date[2]}/${date[1]}/${date[0]}"
        } else {
            "Recently"
        }
    } catch (e: Exception) {
        "Recently"
    }
}