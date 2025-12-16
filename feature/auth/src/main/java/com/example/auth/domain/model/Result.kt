package com.example.auth.domain.model


/**
 * A generic sealed class to wrap API responses
 * Provides clear Success/Error states with data/error messages
 */
sealed class Result<out T> {
    /**
     * Success state with data
     */
    data class Success<T>(val data: T) : Result<T>()

    /**
     * Error state with error details
     */
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val exception: Throwable? = null
    ) : Result<Nothing>()

    /**
     * Loading state (optional - can be managed in ViewModel)
     */
    data object Loading : Result<Nothing>()
}

/**
 * Extension function to check if Result is Success
 */
fun <T> Result<T>.isSuccess(): Boolean = this is Result.Success

/**
 * Extension function to check if Result is Error
 */
fun <T> Result<T>.isError(): Boolean = this is Result.Error

/**
 * Extension function to get data if Success, null otherwise
 */
fun <T> Result<T>.getOrNull(): T? = when (this) {
    is Result.Success -> data
    else -> null
}

/**
 * Extension function to get error message if Error, null otherwise
 */
fun <T> Result<T>.errorMessage(): String? = when (this) {
    is Result.Error -> message
    else -> null
}