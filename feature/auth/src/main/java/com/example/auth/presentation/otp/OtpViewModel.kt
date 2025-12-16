package com.example.auth.presentation.otp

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
 * ViewModel for OTP Verification Screen
 * Manages OTP verification logic and UI state
 */
class OtpViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<OtpUiState>(OtpUiState.Idle)
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    // Form State
    private val _formState = MutableStateFlow(OtpFormState())
    val formState: StateFlow<OtpFormState> = _formState.asStateFlow()

    // Store email for resend
    private var currentEmail: String = ""

    /**
     * Set email for OTP verification
     */
    fun setEmail(email: String) {
        currentEmail = email
    }

    /**
     * Update OTP code field
     */
    fun onCodeChange(code: String) {
        // Only allow digits and max 6 characters
        val filtered = code.filter { it.isDigit() }.take(6)

        _formState.update { state ->
            val error = validateCode(filtered)
            state.copy(
                code = filtered,
                codeError = error,
                isCodeValid = error == null && filtered.length == 6
            )
        }
    }

    /**
     * Verify OTP code with backend
     */
    fun verifyOtp() {
        val currentFormState = _formState.value

        if (currentEmail.isBlank()) {
            _uiState.value = OtpUiState.Error("Email not provided")
            return
        }

        // Final validation
        if (!currentFormState.isCodeValid) {
            _uiState.value = OtpUiState.Error("Please enter a valid 6-digit code")
            return
        }

        viewModelScope.launch {
            _uiState.value = OtpUiState.Loading

            val result = authRepository.confirmOtp(
                email = currentEmail,
                code = currentFormState.code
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

                    OtpUiState.Success(
                        accessToken = result.data.accessToken,
                        refreshToken = result.data.refreshToken
                    )
                }
                is Result.Error -> {
                    OtpUiState.Error(result.message)
                }
                is Result.Loading -> OtpUiState.Loading
            }
        }
    }

    /**
     * Resend OTP code
     */
    fun resendOtp() {
        if (currentEmail.isBlank()) {
            _uiState.value = OtpUiState.Error("Email not provided")
            return
        }

        viewModelScope.launch {
            _uiState.value = OtpUiState.Resending

            val result = authRepository.resendOtp(currentEmail)

            _uiState.value = when (result) {
                is Result.Success -> {
                    OtpUiState.ResendSuccess
                }
                is Result.Error -> {
                    OtpUiState.Error(result.message)
                }
                is Result.Loading -> OtpUiState.Resending
            }

            // Reset to idle after 2 seconds if success
            if (_uiState.value is OtpUiState.ResendSuccess) {
                kotlinx.coroutines.delay(2000)
                resetUiState()
            }
        }
    }

    /**
     * Reset UI state to idle
     */
    fun resetUiState() {
        _uiState.value = OtpUiState.Idle
    }

    /**
     * Clear error state
     */
    fun clearError() {
        if (_uiState.value is OtpUiState.Error) {
            _uiState.value = OtpUiState.Idle
        }
    }

    // ==================== Validation Functions ====================

    private fun validateCode(code: String): String? {
        return when {
            code.isBlank() -> "Code is required"
            code.length < 6 -> "Code must be 6 digits"
            !code.all { it.isDigit() } -> "Code must contain only digits"
            else -> null
        }
    }
}