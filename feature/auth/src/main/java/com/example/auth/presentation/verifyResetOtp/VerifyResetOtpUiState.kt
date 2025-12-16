package com.example.auth.presentation.verifyResetOtp


/**
 * UI State for Verify Reset OTP Screen
 */
sealed class VerifyResetOtpUiState {
    /**
     * Initial idle state
     */
    data object Idle : VerifyResetOtpUiState()

    /**
     * Loading state - verifying OTP
     */
    data object Loading : VerifyResetOtpUiState()

    /**
     * Success state - OTP verified, can proceed to reset password
     * @param email User's email
     * @param otp Verified OTP code
     */
    data class Success(val email: String, val otp: String) : VerifyResetOtpUiState()

    /**
     * Error state - OTP verification failed
     */
    data class Error(val message: String) : VerifyResetOtpUiState()

    /**
     * Resending OTP
     */
    data object Resending : VerifyResetOtpUiState()

    /**
     * OTP resent successfully
     */
    data object ResendSuccess : VerifyResetOtpUiState()
}

/**
 * OTP form state
 */
data class VerifyResetOtpFormState(
    val code: String = "",
    val codeError: String? = null,
    val isCodeValid: Boolean = false
)