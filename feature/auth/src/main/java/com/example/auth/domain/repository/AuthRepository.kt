package com.example.auth.domain.repository

import com.example.auth.data.remote.model.response.AuthResponse
import com.example.auth.data.remote.model.response.MessageResponse
import com.example.auth.data.remote.model.response.RegisterResponse
import com.example.auth.domain.model.Result

/**
 * Repository interface for authentication operations
 * Defines the contract for auth-related data operations
 */
interface AuthRepository {

    /**
     * Register a new user
     * @param email User's email address
     * @param password User's password
     * @param username User's chosen username
     * @return Result containing RegisterResponse or error
     */
    suspend fun register(
        email: String,
        password: String,
        username: String
    ): Result<RegisterResponse>

    /**
     * Confirm email with OTP code
     * @param email User's email address
     * @param code 6-digit OTP code
     * @return Result containing AuthResponse with tokens or error
     */
    suspend fun confirmOtp(
        email: String,
        code: String
    ): Result<AuthResponse>

    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResponse>

    suspend fun forgotPassword(
        email: String
    ) : Result<MessageResponse>

    suspend fun verifyResetOtp(
        email: String,
        otp: String
    ) : Result<MessageResponse>

    suspend fun resetPassword(
        email: String,
        otp: String,
        newPassword: String
    ): Result<AuthResponse>
    /**
     * Resend OTP code to email
     * @param email User's email address
     * @return Result containing success message or error
     */
    suspend fun resendOtp(
        email: String
    ): Result<String>

    // TODO: Add other auth methods as needed
    // suspend fun login(email: String, password: String): Result<AuthResponse>
    // suspend fun refreshToken(token: String): Result<RefreshTokenResponse>
    // suspend fun logout(token: String): Result<Unit>
}