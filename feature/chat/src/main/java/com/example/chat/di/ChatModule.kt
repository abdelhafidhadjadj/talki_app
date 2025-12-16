package com.example.chat.di

import com.example.auth.data.local.TokenManager
import com.example.chat.data.remote.api.ChatApiService
import com.example.chat.data.repository.ChatRepositoryImpl
import com.example.chat.data.socket.SocketManager
import com.example.chat.domain.repository.ChatRepository
import com.example.chat.domain.usecase.*
import com.example.chat.presentation.chatroom.ChatRoomViewModel
import com.example.chat.presentation.rooms.RoomListViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

val chatModule = module {

    // ========== API Service ==========
    single<ChatApiService> {
        get<Retrofit>().create(ChatApiService::class.java)
    }

    // ========== Socket Manager ==========
    single {
        SocketManager(serverUrl = "http://192.168.100.12:3000") // Android emulator
    }

    // ========== Repository ==========
    single<ChatRepository> {
        ChatRepositoryImpl(
            apiService = get(),
            socketManager = get(),
            tokenManager = get() // Pass TokenManager directly
        )
    }

    // ========== Use Cases ==========
    factory { GetChatRoomsUseCase(get()) }
    factory { CreateChatRoomUseCase(get()) }
    factory { ConnectSocketUseCase(get()) }
    factory { DisconnectSocketUseCase(get()) }
    factory { GetMessagesUseCase(get()) }
    factory { SendMessageUseCase(get()) }
    factory { JoinRoomUseCase(get()) }
    factory { LeaveRoomUseCase(get()) }
    factory { ObserveIncomingMessagesUseCase(get()) }
    factory { ObserveConnectionStateUseCase(get()) }

    factory { SearchUsersUseCase(get()) }
    factory { SendInvitationUseCase(get()) }
    factory { GetInvitationsUseCase(get()) }
    factory { RespondToInvitationUseCase(get()) }
    // ========== ViewModels ==========
    viewModel {
        RoomListViewModel(
            getChatRoomsUseCase = get(),
            createChatRoomUseCase = get(),
            connectSocketUseCase = get(),
            disconnectSocketUseCase = get(),
            observeConnectionStateUseCase = get(),
            tokenManager = get() // Pass TokenManager to ViewModel
        )
    }

    viewModel {
        RoomListViewModel(
            getChatRoomsUseCase = get(),
            createChatRoomUseCase = get(),
            connectSocketUseCase = get(),
            disconnectSocketUseCase = get(),
            observeConnectionStateUseCase = get(),
            tokenManager = get()
        )
    }

    // ChatRoomViewModel with roomId parameter
    viewModel { (roomId: String) ->
        ChatRoomViewModel(
            roomId = roomId,
            getMessagesUseCase = get(),
            sendMessageUseCase = get(),
            joinRoomUseCase = get(),
            leaveRoomUseCase = get(),
            observeIncomingMessagesUseCase = get(),
            observeConnectionStateUseCase = get(),
            tokenManager = get()
        )
    }



}