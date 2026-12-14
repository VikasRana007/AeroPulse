package com.vikas.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class NetworkRetryInterceptor(
    private val maxRetries: Int = 3,
    private val initialDelayMs: Long = 1000L
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response: Response? = null
        var exception: IOException? = null
        var tryCount = 0

        while (tryCount < maxRetries) {
            try {
                response?.close()
                response = chain.proceed(request)
                if (response.isSuccessful || response.code !in 500..599) {
                    return response
                }
            } catch (e: IOException) {
                exception = e
            }

            tryCount++
            if (tryCount < maxRetries) {
                try {
                    Thread.sleep(initialDelayMs * (1 shl (tryCount - 1)))
                } catch (e: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw IOException("Network retry interrupted", e)
                }
            }
        }

        return response ?: throw exception ?: IOException("Failed to execute network request after $maxRetries attempts")
    }
}
