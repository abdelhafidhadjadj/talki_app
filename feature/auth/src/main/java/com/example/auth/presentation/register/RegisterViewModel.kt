package com.example.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.domain.model.Result
import com.example.auth.domain.repository.AuthRepository
import com.example.utils.isEmailSimple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Registration Screen
 * Manages registration logic, form validation, and UI state
 */
class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    // Form State
    private val _formState = MutableStateFlow(RegisterFormState())
    val formState: StateFlow<RegisterFormState> = _formState.asStateFlow()

    /**
     * Update email field and validate
     */
    fun onEmailChange(email: String) {
        _formState.update { state ->
            val error = validateEmail(email)
            state.copy(
                email = email,
                emailError = error,
                isFormValid = isFormValid(
                    emailError = error,
                    usernameError = state.usernameError,
                    passwordError = state.passwordError,
                    confirmPasswordError = state.confirmPasswordError,
                    email = email,
                    username = state.username,
                    password = state.password,
                    confirmPassword = state.confirmPassword
                )
            )
        }
    }

    /**
     * Update username field and validate
     */
    fun onUsernameChange(username: String) {
        _formState.update { state ->
            val error = validateUsername(username)
            state.copy(
                username = username,
                usernameError = error,
                isFormValid = isFormValid(
                    emailError = state.emailError,
                    usernameError = error,
                    passwordError = state.passwordError,
                    confirmPasswordError = state.confirmPasswordError,
                    email = state.email,
                    username = username,
                    password = state.password,
                    confirmPassword = state.confirmPassword
                )
            )
        }
    }

    /**
     * Update password field and validate
     */
    fun onPasswordChange(password: String) {
        _formState.update { state ->
            val error = validatePassword(password)
            val confirmError = if (state.confirmPassword.isNotEmpty()) {
                validateConfirmPassword(password, state.confirmPassword)
            } else {
                state.confirmPasswordError
            }

            state.copy(
                password = password,
                passwordError = error,
                confirmPasswordError = confirmError,
                isFormValid = isFormValid(
                    emailError = state.emailError,
                    usernameError = state.usernameError,
                    passwordError = error,
                    confirmPasswordError = confirmError,
                    email = state.email,
                    username = state.username,
                    password = password,
                    confirmPassword = state.confirmPassword
                )
            )
        }
    }

    /**
     * Update confirm password field and validate
     */
    fun onConfirmPasswordChange(confirmPassword: String) {
        _formState.update { state ->
            val error = validateConfirmPassword(state.password, confirmPassword)
            state.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = error,
                isFormValid = isFormValid(
                    emailError = state.emailError,
                    usernameError = state.usernameError,
                    passwordError = state.passwordError,
                    confirmPasswordError = error,
                    email = state.email,
                    username = state.username,
                    password = state.password,
                    confirmPassword = confirmPassword
                )
            )
        }
    }

    /**
     * Register user with backend
     */
    fun register() {
        val currentFormState = _formState.value

        // Final validation
        if (!currentFormState.isFormValid) {
            _uiState.value = RegisterUiState.Error("Please fix all errors before submitting")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading

            val result = authRepository.register(
                email = currentFormState.email,
                password = currentFormState.password,
                username = currentFormState.username
            )

            _uiState.value = when (result) {
                is Result.Success -> {
                    RegisterUiState.Success(
                        email = currentFormState.email,
                        username = currentFormState.username
                    )
                }
                is Result.Error -> {
                    RegisterUiState.Error(result.message)
                }
                is Result.Loading -> RegisterUiState.Loading
            }
        }
    }

    /**
     * Reset UI state to idle
     */
    fun resetUiState() {
        _uiState.value = RegisterUiState.Idle
    }

    /**
     * Reset error state
     */
    fun clearError() {
        if (_uiState.value is RegisterUiState.Error) {
            _uiState.value = RegisterUiState.Idle
        }
    }

    // ==================== Validation Functions ====================

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !email.isEmailSimple() -> "Please enter a valid email"
            else -> null
        }
    }

    private fun validateUsername(username: String): String? {
        return when {
            username.isBlank() -> "Username is required"
            username.length < 3 -> "Username must be at least 3 characters"
            username.length > 20 -> "Username must not exceed 20 characters"
            !username.matches(Regex("^[a-zA-Z0-9_]+$")) ->
                "Username can only contain letters, numbers, and underscores"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Password is required"
            password.length < 8 -> "Password must be at least 8 characters"
            !password.any { it.isUpperCase() } -> "Password must contain an uppercase letter"
            !password.any { it.isLowerCase() } -> "Password must contain a lowercase letter"
            !password.any { it.isDigit() } -> "Password must contain a number"
            !password.any { !it.isLetterOrDigit() } -> "Password must contain a special character"
            else -> null
        }
    }

    private fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isBlank() -> "Please confirm your password"
            confirmPassword != password -> "Passwords do not match"
            else -> null
        }
    }

    private fun isFormValid(
        emailError: String?,
        usernameError: String?,
        passwordError: String?,
        confirmPasswordError: String?,
        email: String,
        username: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        return emailError == null &&
                usernameError == null &&
                passwordError == null &&
                confirmPasswordError == null &&
                email.isNotBlank() &&
                username.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank()
    }
}