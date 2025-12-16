package com.example.auth.presentation.resetPassword


/**
 * UI State for Reset Password Screen
 */
sealed class ResetPasswordUiState {
    /**
     * Initial idle state
     */
    data object Idle : ResetPasswordUiState()

    /**
     * Loading state - resetting password
     */
    data object Loading : ResetPasswordUiState()

    /**
     * Success state - password reset successfully
     */
    data object Success : ResetPasswordUiState()

    /**
     * Error state - password reset failed
     */
    data class Error(val message: String) : ResetPasswordUiState()
}

/**
 * Form validation state
 */
data class ResetPasswordFormState(
    val newPassword: String = "",
    val confirmPassword: String = "",

    // Field errors
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,

    // Form validity
    val isFormValid: Boolean = false
)