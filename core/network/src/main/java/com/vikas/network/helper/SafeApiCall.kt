package com.vikas.network.helper

import com.vikas.network.model.NetworkResult
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> safeApiCall(apiCall: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(apiCall())
    } catch (e: HttpException) {
        val code = e.code()
        val message = e.message() ?: "HTTP Error $code"
        if (code == 401) {
            NetworkResult.Unauthorized(message)
        } else {
            NetworkResult.Error(code = code, message = message, throwable = e)
        }
    } catch (e: IOException) {
        NetworkResult.NetworkError(message = e.localizedMessage ?: "No internet connection", throwable = e)
    } catch (e: Exception) {
        NetworkResult.Error(message = e.localizedMessage ?: "An unexpected error occurred", throwable = e)
    }
}
