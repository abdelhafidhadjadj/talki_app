package com.example.auth.presentation.resetPassword


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.data.local.TokenManager
import com.example.auth.domain.model.Result
import com.example.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Reset Password Screen
 * Handles password reset with verified OTP
 */
class ResetPasswordViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<ResetPasswordUiState>(ResetPasswordUiState.Idle)
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    // Form State
    private val _formState = MutableStateFlow(ResetPasswordFormState())
    val formState: StateFlow<ResetPasswordFormState> = _formState.asStateFlow()

    // Store email and OTP
    private var currentEmail: String = ""
    private var currentOtp: String = ""

    /**
     * Set email and OTP from verification screen
     */
    fun setCredentials(email: String, otp: String) {
        currentEmail = email
        currentOtp = otp
    }

    /**
     * Update new password field
     */
    fun onNewPasswordChange(password: String) {
        _formState.update { state ->
            val error = validatePassword(password)
            val confirmError = if (state.confirmPassword.isNotEmpty()) {
                validateConfirmPassword(password, state.confirmPassword)
            } else {
                state.confirmPasswordError
            }

            state.copy(
                newPassword = password,
                newPasswordError = error,
                confirmPasswordError = confirmError,
                isFormValid = isFormValid(
                    newPasswordError = error,
                    confirmPasswordError = confirmError,
                    newPassword = password,
                    confirmPassword = state.confirmPassword
                )
            )
        }
    }

    /**
     * Update confirm password field
     */
    fun onConfirmPasswordChange(password: String) {
        _formState.update { state ->
            val error = validateConfirmPassword(state.newPassword, password)
            state.copy(
                confirmPassword = password,
                confirmPasswordError = error,
                isFormValid = isFormValid(
                    newPasswordError = state.newPasswordError,
                    confirmPasswordError = error,
                    newPassword = state.newPassword,
                    confirmPassword = password
                )
            )
        }
    }

    /**
     * Reset password
     */
    fun resetPassword() {
        val currentFormState = _formState.value

        if (currentEmail.isBlank() || currentOtp.isBlank()) {
            _uiState.value = ResetPasswordUiState.Error("Invalid reset session")
            return
        }

        if (!currentFormState.isFormValid) {
            _uiState.value = ResetPasswordUiState.Error("Please fix all errors before submitting")
            return
        }

        viewModelScope.launch {
            _uiState.value = ResetPasswordUiState.Loading

            val result = authRepository.resetPassword(
                email = currentEmail,
                otp = currentOtp,
                newPassword = currentFormState.newPassword
            )

            _uiState.value = when (result) {
                is Result.Success -> {
                    // Save tokens (auto-login after reset)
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

                    ResetPasswordUiState.Success
                }
                is Result.Error -> {
                    ResetPasswordUiState.Error(result.message)
                }
                is Result.Loading -> ResetPasswordUiState.Loading
            }
        }
    }

    /**
     * Reset UI state
     */
    fun resetUiState() {
        _uiState.value = ResetPasswordUiState.Idle
    }

    /**
     * Clear error
     */
    fun clearError() {
        if (_uiState.value is ResetPasswordUiState.Error) {
            _uiState.value = ResetPasswordUiState.Idle
        }
    }

    // ==================== Validation ====================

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
        newPasswordError: String?,
        confirmPasswordError: String?,
        newPassword: String,
        confirmPassword: String
    ): Boolean {
        return newPasswordError == null &&
                confirmPasswordError == null &&
                newPassword.isNotBlank() &&
                confirmPassword.isNotBlank()
    }
}