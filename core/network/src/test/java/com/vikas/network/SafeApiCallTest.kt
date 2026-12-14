package com.vikas.network

import com.vikas.network.helper.safeApiCall
import com.vikas.network.model.NetworkResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SafeApiCallTest {

    @Test
    fun safeApiCall_successfulCall_returnsSuccess() = runBlocking {
        val result = safeApiCall { "Test Data" }
        assertTrue(result is NetworkResult.Success)
        assertEquals("Test Data", (result as NetworkResult.Success).data)
    }

    @Test
    fun safeApiCall_ioException_returnsNetworkError() = runBlocking {
        val result = safeApiCall<String> { throw IOException("No network connection") }
        assertTrue(result is NetworkResult.NetworkError)
        assertEquals("No network connection", (result as NetworkResult.NetworkError).message)
    }

    @Test
    fun safeApiCall_genericException_returnsError() = runBlocking {
        val result = safeApiCall<String> { throw IllegalStateException("Custom error") }
        assertTrue(result is NetworkResult.Error)
        assertEquals("Custom error", (result as NetworkResult.Error).message)
    }
}
