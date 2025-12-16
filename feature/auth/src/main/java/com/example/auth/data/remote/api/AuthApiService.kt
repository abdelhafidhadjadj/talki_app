package com.example.auth.data.remote.api


import com.example.auth.data.remote.model.request.*
import com.example.auth.data.remote.model.response.AuthResponse
import com.example.auth.data.remote.model.response.MessageResponse
import com.example.auth.data.remote.model.response.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Authentication API service interface
 * Defines all authentication-related endpoints
 */
interface AuthApiService {

    /**
     * Register a new user with email and password
     * @param request Contains email, password, and username
     * @return RegisterResponse with user data (no tokens until email confirmed)
     */
    @POST("auth/register-password")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    /**
     * Confirm email with OTP code
     * @param request Contains email and 6-digit OTP code
     * @return AuthResponse with access token, refresh token, and user data
     */
    @POST("auth/confirm-otp")
    suspend fun confirmOtp(
        @Body request: ConfirmOtpRequest
    ): Response<AuthResponse>

    /**
     * Login with email and password
     * @param request Contains email and password
     * @return AuthResponse with access token, refresh token, and user data
     */
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>


    /**
     * Resend OTP code to email
     * @param request Contains email
     * @return MessageResponse with success message
     */
    @POST("auth/resend-otp")
    suspend fun resendOtp(
        @Body request: ResendOtpRequest
    ): Response<MessageResponse>

    /**
     * Request password reset
     * @param request Contains email
     * @return MessageResponse with success message
     */
    @POST("auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Response<MessageResponse>

    /**
     * Send Reset OTP code to email
     * @param request Contains email, otp
     * @return MessageResponse with success message
     */
    @POST("auth/verify-reset-otp")
    suspend fun verifyResetOtp(
        @Body request: VerifyResetOtpRequest
    ): Response<MessageResponse>

    /**
     * Send Reset OTP code to email
     * @param request Contains email, otp
     * @return MessageResponse with success message
     */
    @POST("auth/reset-password-otp")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): Response<AuthResponse>


    // @POST("auth/refresh")
    // suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshTokenResponse>

    // @POST("auth/logout")
    // suspend fun logout(@Body request: LogoutRequest): Response<MessageResponse>
}