package com.example.chat.data.remote.api

import com.example.chat.data.remote.model.request.EncryptionPreferencesRequest
import com.example.chat.data.remote.model.response.EncryptionPreferencesResponse
import retrofit2.Response
import retrofit2.http.*

interface EncryptionApiService {

    @GET("chat/preferences")
    suspend fun getEncryptionPreferences(): Response<EncryptionPreferencesResponse>

    @PUT("chat/preferences")
    suspend fun updateEncryptionPreferences(
        @Body preferences: EncryptionPreferencesRequest
    ): Response<ApiResponse<Unit>>

    @POST("chat/test")
    suspend fun testEncryption(
        @Body testData: EncryptionTestRequest
    ): Response<EncryptionTestResponse>

    @POST("chat/keys/generate")
    suspend fun generateRSAKeys(
        @Body password: Map<String, String>
    ): Response<ApiResponse<RSAKeysResponse>>

    @GET("chat/keys/public/{userId}")
    suspend fun getUserPublicKey(
        @Path("userId") userId: String
    ): Response<PublicKeyResponse>
}



data class RSAKeysResponse(
    val publicKey: String
)

data class PublicKeyResponse(
    val publicKey: String?
)

data class EncryptionTestRequest(
    val text: String,
    val method: String,
    val key: Any?
)

data class EncryptionTestResponse(
    val original: String,
    val encrypted: String,
    val decrypted: String,
    val method: String,
    val metadata: Any?
)