package com.example.auth.presentation.login

/**
 * UI State for Login Screen
 */
sealed class LoginUiState {
    /**
     * Initial idle state
     */
    data object Idle : LoginUiState()

    /**
     * Loading state - login in progress
     */
    data object Loading : LoginUiState()

    /**
     * Success state - login successful
     */
    data object Success : LoginUiState()

    /**
     * Error state - login failed
     * @param message Error message to display
     */
    data class Error(val message: String) : LoginUiState()
}

/**
 * Form validation state
 */
data class LoginFormState(
    val email: String = "",
    val password: String = "",

    // Field errors
    val emailError: String? = null,
    val passwordError: String? = null,

    // Form validity
    val isFormValid: Boolean = false
)