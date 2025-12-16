package com.example.auth.presentation.forgotPassword




/**
 * UI State for Forgot Password Screen
 */
sealed class ForgotPasswordUiState {
    /**
     * Initial idle state
     */
    data object Idle : ForgotPasswordUiState()

    /**
     * Loading state - sending OTP
     */
    data object Loading : ForgotPasswordUiState()

    /**
     * Success state - OTP sent successfully
     * @param email User's email for verification screen
     */
    data class Success(val email: String) : ForgotPasswordUiState()

    /**
     * Error state - failed to send OTP
     * @param message Error message to display
     */
    data class Error(val message: String) : ForgotPasswordUiState()
}

/**
 * Form validation state
 */
data class ForgotPasswordFormState(
    val email: String = "",
    val emailError: String? = null,
    val isFormValid: Boolean = false
)