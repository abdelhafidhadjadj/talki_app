package com.example.auth.presentation.otp

/**
 * UI State for OTP Verification Screen
 * Represents all possible states during OTP verification flow
 */
sealed class OtpUiState {
    /**
     * Initial idle state
     */
    data object Idle : OtpUiState()

    /**
     * Loading state - OTP verification in progress
     */
    data object Loading : OtpUiState()

    /**
     * Success state - OTP verified successfully
     * @param accessToken JWT access token
     * @param refreshToken JWT refresh token
     */
    data class Success(
        val accessToken: String,
        val refreshToken: String
    ) : OtpUiState()

    /**
     * Error state - OTP verification failed
     * @param message Error message to display
     */
    data class Error(val message: String) : OtpUiState()

    /**
     * Resending OTP
     */
    data object Resending : OtpUiState()

    /**
     * OTP resent successfully
     */
    data object ResendSuccess : OtpUiState()
}

/**
 * OTP form state
 */
data class OtpFormState(
    val code: String = "",
    val codeError: String? = null,
    val isCodeValid: Boolean = false
)