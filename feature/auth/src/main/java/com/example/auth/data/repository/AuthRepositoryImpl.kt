package com.example.auth.data.repository

import com.example.auth.data.remote.api.AuthApiService
import com.example.auth.data.remote.model.request.*
import com.example.auth.data.remote.model.response.AuthResponse
import com.example.auth.data.remote.model.response.ErrorResponse
import com.example.auth.data.remote.model.response.MessageResponse
import com.example.auth.data.remote.model.response.RegisterResponse
import com.example.auth.domain.model.Result
import com.example.auth.domain.repository.AuthRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

/**
 * Implementation of AuthRepository
 * Handles API calls and error handling for authentication operations
 */
class AuthRepositoryImpl(
    private val apiService: AuthApiService
) : AuthRepository {

    private val gson = Gson()

    override suspend fun register(
        email: String,
        password: String,
        username: String
    ): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        try {
            val request = RegisterRequest(
                email = email.trim(),
                password = password,
                username = username.trim()
            )

            val response = apiService.register(request)
            handleResponse(response)

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    override suspend fun login(
        email: String,
        password: String
    ): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val request = LoginRequest(
                email = email.trim(),
                password = password
            )

            val response = apiService.login(request)
            handleResponse(response)

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    override suspend fun confirmOtp(
        email: String,
        code: String
    ): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val request = ConfirmOtpRequest(
                email = email.trim(),
                code = code.trim()
            )

            val response = apiService.confirmOtp(request)
            handleResponse(response)

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    override suspend fun resendOtp(
        email: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = ResendOtpRequest(
                email = email.trim()
            )

            val response = apiService.resendOtp(request)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.Success(body.message)
                } else {
                    Result.Error(
                        message = "Empty response from server",
                        statusCode = response.code()
                    )
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMessage = if (errorBody != null) {
                    try {
                        val errorResponse = gson.fromJson(errorBody, ErrorResponse::class.java)
                        errorResponse.message ?: errorResponse.error ?: "Failed to resend OTP"
                    } catch (e: Exception) {
                        "Error: ${response.code()} - ${response.message()}"
                    }
                } else {
                    "Error: ${response.code()} - ${response.message()}"
                }

                Result.Error(
                    message = errorMessage,
                    statusCode = response.code()
                )
            }

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    override suspend fun forgotPassword(
        email: String
    ): Result<MessageResponse> = withContext(Dispatchers.IO) {
        try {
            val request = ForgotPasswordRequest(
                email = email.trim()
            )

            val response = apiService.forgotPassword(request)
            handleResponse(response)

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    override suspend fun verifyResetOtp(
        email: String,
        otp: String
    ): Result<MessageResponse> = withContext(Dispatchers.IO) {
        try {
            val request = VerifyResetOtpRequest(
                email = email.trim(),
                otp = otp.trim()
            )

            val response = apiService.verifyResetOtp(request)
            handleResponse(response)

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    override suspend fun resetPassword(
        email: String,
        otp: String,
        newPassword: String
    ): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val request = ResetPasswordRequest(
                email = email.trim(),
                otp = otp.trim(),
                newPassword = newPassword
            )

            val response = apiService.resetPassword(request)
            handleResponse(response)

        } catch (e: IOException) {
            Result.Error(
                message = "Network error. Please check your internet connection.",
                exception = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = "An unexpected error occurred: ${e.localizedMessage}",
                exception = e
            )
        }
    }

    /**
     * Generic response handler
     * Parses successful and error responses
     */
    private fun <T> handleResponse(response: Response<T>): Result<T> {
        return if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.Success(body)
            } else {
                Result.Error(
                    message = "Empty response from server",
                    statusCode = response.code()
                )
            }
        } else {
            val errorBody = response.errorBody()?.string()
            val errorMessage = if (errorBody != null) {
                try {
                    val errorResponse = gson.fromJson(errorBody, ErrorResponse::class.java)
                    errorResponse.message ?: errorResponse.error ?: "Unknown error occurred"
                } catch (e: Exception) {
                    "Error: ${response.code()} - ${response.message()}"
                }
            } else {
                "Error: ${response.code()} - ${response.message()}"
            }

            Result.Error(
                message = errorMessage,
                statusCode = response.code()
            )
        }
    }
}