package com.example.auth.domain.usecase

import com.example.auth.data.local.TokenManager

/**
 * Use case to check if user is authenticated
 */
class CheckAuthStateUseCase(
    private val tokenManager: TokenManager
) {
    /**
     * Check if user is logged in
     * @return true if user has valid tokens
     */
    suspend fun isUserLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    /**
     * Get user email
     */
    suspend fun getUserEmail(): String? {
        return tokenManager.getUserEmail()
    }

    /**
     * Get username
     */
    suspend fun getUsername(): String? {
        return tokenManager.getUsername()
    }
}