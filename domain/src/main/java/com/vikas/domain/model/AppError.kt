package com.vikas.domain.model

sealed interface AppError {
    data class NetworkError(val statusCode: Int? = null, val message: String) : AppError
    data class DatabaseError(val message: String, val throwable: Throwable? = null) : AppError
    data class ValidationError(val field: String, val message: String) : AppError
    data class UnknownError(val message: String, val throwable: Throwable? = null) : AppError
}
