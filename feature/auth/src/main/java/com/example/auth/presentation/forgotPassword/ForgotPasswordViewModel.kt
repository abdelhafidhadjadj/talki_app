package com.example.auth.presentation.forgotPassword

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
 * ViewModel for Forgot Password Screen
 * Manages password reset request logic
 */
class ForgotPasswordViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<ForgotPasswordUiState>(ForgotPasswordUiState.Idle)
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    // Form State
    private val _formState = MutableStateFlow(ForgotPasswordFormState())
    val formState: StateFlow<ForgotPasswordFormState> = _formState.asStateFlow()

    /**
     * Update email field and validate
     */
    fun onEmailChange(email: String) {
        _formState.update { state ->
            val error = validateEmail(email)
            state.copy(
                email = email,
                emailError = error,
                isFormValid = error == null && email.isNotBlank()
            )
        }
    }

    /**
     * Request password reset OTP
     */
    fun requestPasswordReset() {
        val currentFormState = _formState.value

        if (!currentFormState.isFormValid) {
            _uiState.value = ForgotPasswordUiState.Error("Please enter a valid email")
            return
        }

        viewModelScope.launch {
            _uiState.value = ForgotPasswordUiState.Loading

            val result = authRepository.forgotPassword(
                email = currentFormState.email
            )

            _uiState.value = when (result) {
                is Result.Success -> {
                    ForgotPasswordUiState.Success(email = currentFormState.email)
                }
                is Result.Error -> {
                    ForgotPasswordUiState.Error(result.message)
                }
                is Result.Loading -> ForgotPasswordUiState.Loading
            }
        }
    }

    /**
     * Reset UI state to idle
     */
    fun resetUiState() {
        _uiState.value = ForgotPasswordUiState.Idle
    }

    /**
     * Clear error state
     */
    fun clearError() {
        if (_uiState.value is ForgotPasswordUiState.Error) {
            _uiState.value = ForgotPasswordUiState.Idle
        }
    }

    // ==================== Validation ====================

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !email.isEmailSimple() -> "Please enter a valid email"
            else -> null
        }
    }
}