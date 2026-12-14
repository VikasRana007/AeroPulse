package com.vikas.network.model

sealed interface NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>
    data class Error(val code: Int? = null, val message: String, val throwable: Throwable? = null) : NetworkResult<Nothing>
    data class NetworkError(val message: String = "No internet connection", val throwable: Throwable? = null) : NetworkResult<Nothing>
    data class Unauthorized(val message: String = "Unauthorized access") : NetworkResult<Nothing>
}

inline fun <T> NetworkResult<T>.onSuccess(action: (data: T) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Success) action(data)
    return this
}

inline fun <T> NetworkResult<T>.onError(action: (code: Int?, message: String) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.Error) action(code, message)
    return this
}

inline fun <T> NetworkResult<T>.onNetworkError(action: (message: String) -> Unit): NetworkResult<T> {
    if (this is NetworkResult.NetworkError) action(message)
    return this
}
