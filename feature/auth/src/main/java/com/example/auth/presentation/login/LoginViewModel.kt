package com.example.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.data.local.TokenManager
import com.example.auth.domain.model.Result
import com.example.auth.domain.repository.AuthRepository
import com.example.utils.isEmailSimple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Login Screen
 * Manages login logic, form validation, and UI state
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Form State
    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()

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
                    passwordError = state.passwordError,
                    email = email,
                    password = state.password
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
            state.copy(
                password = password,
                passwordError = error,
                isFormValid = isFormValid(
                    emailError = state.emailError,
                    passwordError = error,
                    email = state.email,
                    password = password
                )
            )
        }
    }

    /**
     * Login user with backend
     */
    fun login() {
        val currentFormState = _formState.value

        // Final validation
        if (!currentFormState.isFormValid) {
            _uiState.value = LoginUiState.Error("Please fix all errors before submitting")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading

            val result = authRepository.login(
                email = currentFormState.email,
                password = currentFormState.password
            )

            _uiState.value = when (result) {
                is Result.Success -> {
                    // Save tokens
                    tokenManager.saveTokens(
                        accessToken = result.data.accessToken,
                        refreshToken = result.data.refreshToken
                    )

                    // Save user info
                    tokenManager.saveUserInfo(
                        userId = result.data.user.id,
                        email = result.data.user.email,
                        username = result.data.user.username
                    )

                    LoginUiState.Success
                }
                is Result.Error -> {
                    LoginUiState.Error(result.message)
                }
                is Result.Loading -> LoginUiState.Loading
            }
        }
    }

    /**
     * Reset UI state to idle
     */
    fun resetUiState() {
        _uiState.value = LoginUiState.Idle
    }

    /**
     * Clear error state
     */
    fun clearError() {
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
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

    private fun isFormValid(
        emailError: String?,
        passwordError: String?,
        email: String,
        password: String
    ): Boolean {
        return emailError == null &&
                passwordError == null &&
                email.isNotBlank() &&
                password.isNotBlank()
    }
}