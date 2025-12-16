package com.example.chat.data.remote.api

import com.example.chat.data.remote.model.request.CreateRoomRequest
import com.example.chat.data.remote.model.request.RespondInvitationRequest
import com.example.chat.data.remote.model.request.SendInvitationRequest
import com.example.chat.data.remote.model.response.*
import retrofit2.Response
import retrofit2.http.*

interface ChatApiService {

    // ========== CHAT ROOMS ==========

    @POST("chat/rooms")
    suspend fun createChatRoom(
        @Body request: CreateRoomRequest
    ): Response<ApiResponse<RoomData>>

    @GET("chat/rooms")
    suspend fun getUserRooms(): Response<ApiResponse<RoomsData>>

    @GET("chat/rooms/{roomId}")
    suspend fun getRoomDetails(
        @Path("roomId") roomId: String
    ): Response<ApiResponse<RoomDetailsResponse>>

    // ========== MESSAGES ==========

    @GET("chat/rooms/{roomId}/messages")
    suspend fun getMessages(
        @Path("roomId") roomId: String,
        @Query("limit") limit: Int? = 50,
        @Query("before") before: String? = null,
        @Query("after") after: String? = null
    ): Response<ApiResponse<MessagesData>>

    // ========== ROOM MEMBERS ==========

    @POST("chat/rooms/{roomId}/members")
    suspend fun addMember(
        @Path("roomId") roomId: String,
        @Body userIdMap: Map<String, String>
    ): Response<ApiResponse<Unit>>

    @DELETE("chat/rooms/{roomId}/members/{userId}")
    suspend fun removeMember(
        @Path("roomId") roomId: String,
        @Path("userId") userId: String
    ): Response<ApiResponse<Unit>>

    // ========== USER SEARCH ==========

    @GET("chat/users/search")
    suspend fun searchUsers(
        @Query("query") query: String
    ): Response<ApiResponse<UsersSearchData>>

// ========== INVITATIONS ==========

    @POST("chat/rooms/{roomId}/invitations")
    suspend fun sendInvitation(
        @Path("roomId") roomId: String,
        @Body request: SendInvitationRequest
    ): Response<ApiResponse<InvitationData>>

    @GET("chat/invitations")
    suspend fun getUserInvitations(
        @Query("status") status: String? = null
    ): Response<ApiResponse<InvitationsData>>

    @POST("chat/invitations/{invitationId}/respond")
    suspend fun respondToInvitation(
        @Path("invitationId") invitationId: String,
        @Body request: RespondInvitationRequest
    ): Response<ApiResponse<Unit>>


}




// ========== DATA CLASSES ==========

data class UsersSearchData(
    val users: List<UserSearchResponse>
)

data class InvitationData(
    val invitation: InvitationResponse
)

data class InvitationsData(
    val invitations: List<InvitationResponse>
)



// ========== API RESPONSE WRAPPERS ==========

data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

data class RoomData(
    val room: ChatRoomResponse
)

data class RoomsData(
    val rooms: List<ChatRoomResponse>
)

data class MessagesData(
    val messages: List<MessageResponse>,
    val hasMore: Boolean? = null
)