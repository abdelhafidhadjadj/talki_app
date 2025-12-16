package com.example.splash.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.domain.usecase.CheckAuthStateUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Splash screen state
 */
sealed class SplashState {
    object Loading : SplashState()
    object Authenticated : SplashState()
    object Unauthenticated : SplashState()
}

/**
 * ViewModel for Splash Screen
 * Checks authentication state and determines navigation
 */
class SplashViewModel(
    private val checkAuthStateUseCase: CheckAuthStateUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        viewModelScope.launch {
            // Add minimum delay for splash animation
            delay(1000) // 1 second minimum splash

            val isLoggedIn = checkAuthStateUseCase.isUserLoggedIn()

            _state.value = if (isLoggedIn) {
                SplashState.Authenticated
            } else {
                SplashState.Unauthenticated
            }
        }
    }
}