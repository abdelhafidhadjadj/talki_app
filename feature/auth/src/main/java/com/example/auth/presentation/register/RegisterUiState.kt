package com.example.auth.presentation.register

/**
 * UI State for Registration Screen
 * Represents all possible states during registration flow
 */
sealed class RegisterUiState {
    /**
     * Initial idle state
     */
    data object Idle : RegisterUiState()

    /**
     * Loading state - registration in progress
     */
    data object Loading : RegisterUiState()

    /**
     * Success state - registration successful, ready to verify OTP
     * @param email User's email (needed for OTP screen)
     * @param username User's username
     */
    data class Success(val email: String, val username: String) : RegisterUiState()

    /**
     * Error state - registration failed
     * @param message Error message to display
     */
    data class Error(val message: String) : RegisterUiState()
}

/**
 * Form validation state
 */
data class RegisterFormState(
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",

    // Field errors
    val emailError: String? = null,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,

    // Form validity
    val isFormValid: Boolean = false
)