package com.example.auth.presentation.verifyResetOtp


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.domain.model.Result
import com.example.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Verify Reset OTP Screen
 * Verifies OTP before allowing password reset
 */
class VerifyResetOtpViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<VerifyResetOtpUiState>(VerifyResetOtpUiState.Idle)
    val uiState: StateFlow<VerifyResetOtpUiState> = _uiState.asStateFlow()

    // Form State
    private val _formState = MutableStateFlow(VerifyResetOtpFormState())
    val formState: StateFlow<VerifyResetOtpFormState> = _formState.asStateFlow()

    // Store email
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
     * Verify reset OTP
     */
    fun verifyOtp() {
        val currentFormState = _formState.value

        if (currentEmail.isBlank()) {
            _uiState.value = VerifyResetOtpUiState.Error("Email not provided")
            return
        }

        if (!currentFormState.isCodeValid) {
            _uiState.value = VerifyResetOtpUiState.Error("Please enter a valid 6-digit code")
            return
        }

        viewModelScope.launch {
            _uiState.value = VerifyResetOtpUiState.Loading

            val result = authRepository.verifyResetOtp(
                email = currentEmail,
                otp = currentFormState.code
            )

            _uiState.value = when (result) {
                is Result.Success -> {
                    VerifyResetOtpUiState.Success(
                        email = currentEmail,
                        otp = currentFormState.code
                    )
                }
                is Result.Error -> {
                    VerifyResetOtpUiState.Error(result.message)
                }
                is Result.Loading -> VerifyResetOtpUiState.Loading
            }
        }
    }

    /**
     * Resend OTP
     */
    fun resendOtp() {
        if (currentEmail.isBlank()) {
            _uiState.value = VerifyResetOtpUiState.Error("Email not provided")
            return
        }

        viewModelScope.launch {
            _uiState.value = VerifyResetOtpUiState.Resending

            val result = authRepository.forgotPassword(currentEmail)

            _uiState.value = when (result) {
                is Result.Success -> {
                    VerifyResetOtpUiState.ResendSuccess
                }
                is Result.Error -> {
                    VerifyResetOtpUiState.Error(result.message)
                }
                is Result.Loading -> VerifyResetOtpUiState.Resending
            }

            // Reset to idle after success
            if (_uiState.value is VerifyResetOtpUiState.ResendSuccess) {
                kotlinx.coroutines.delay(2000)
                resetUiState()
            }
        }
    }

    /**
     * Reset UI state
     */
    fun resetUiState() {
        _uiState.value = VerifyResetOtpUiState.Idle
    }

    /**
     * Clear error
     */
    fun clearError() {
        if (_uiState.value is VerifyResetOtpUiState.Error) {
            _uiState.value = VerifyResetOtpUiState.Idle
        }
    }

    // ==================== Validation ====================

    private fun validateCode(code: String): String? {
        return when {
            code.isBlank() -> "Code is required"
            code.length < 6 -> "Code must be 6 digits"
            !code.all { it.isDigit() } -> "Code must contain only digits"
            else -> null
        }
    }
}