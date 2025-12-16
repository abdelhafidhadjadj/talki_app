package com.example.auth.di

import com.example.auth.data.local.TokenManager
import com.example.auth.data.remote.api.AuthApiService
import com.example.auth.data.repository.AuthRepositoryImpl
import com.example.auth.domain.repository.AuthRepository
import com.example.auth.domain.usecase.CheckAuthStateUseCase
import com.example.auth.presentation.forgotPassword.ForgotPasswordViewModel
import com.example.auth.presentation.login.LoginViewModel
import com.example.auth.presentation.register.RegisterViewModel
import com.example.auth.presentation.otp.OtpViewModel
import com.example.auth.presentation.resetPassword.ResetPasswordViewModel
import com.example.auth.presentation.verifyResetOtp.VerifyResetOtpViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin dependency injection module
 * Provides all dependencies for the auth feature
 */
val authModule = module {

    // TokenManager - Singleton
    single { TokenManager(androidContext()) }

    // Network - Singleton
    single { NetworkModule.provideGson() }
    single { NetworkModule.provideOkHttpClient(get()) }
    single { NetworkModule.provideRetrofit(get(), get()) }
    single { NetworkModule.provideAuthApiService(get()) }

    // Repository - Singleton
    single<AuthRepository> { AuthRepositoryImpl(get()) }

    // Use Cases
    single { CheckAuthStateUseCase(get()) }

    // ViewModels
    viewModel { RegisterViewModel(get()) }
    viewModel { OtpViewModel(get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    viewModel { VerifyResetOtpViewModel(get()) }
    viewModel { ResetPasswordViewModel(get(), get()) }
}