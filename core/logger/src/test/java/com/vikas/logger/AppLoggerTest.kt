package com.vikas.logger

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import timber.log.Timber

class AppLoggerTest {

    private val productionLogger = ProductionLogger()

    @Before
    fun setUp() {
        Timber.uprootAll()
        Timber.plant(object : Timber.Tree() {
            override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                // No-op tree for host JVM unit test environment
            }
        })
    }

    @Test
    fun timberLogger_canBeInstantiated_andExecutesWithoutExceptions() {
        val timberLogger = TimberLogger()
        timberLogger.d("TEST_TAG", "Debug message")
        timberLogger.i("TEST_TAG", "Info message")
        timberLogger.w("TEST_TAG", "Warning message", RuntimeException("Warn error"))
        timberLogger.e("TEST_TAG", "Error message", RuntimeException("Test error"))
    }

    @Test
    fun productionLogger_canBeInstantiated_andExecutesSafely() {
        productionLogger.d("TEST_TAG", "Debug message")
        productionLogger.i("TEST_TAG", "Info message")
        productionLogger.w("TEST_TAG", "Warning message")
        productionLogger.e("TEST_TAG", "Error message")
    }

    @Test
    fun productionLogger_sanitizesSensitiveTokensAndEmails() {
        val rawMessage = "User test@example.com failed login with token=abc123secret"
        val sanitized = productionLogger.sanitizeMessage(rawMessage)

        assertEquals("User ***EMAIL_MASKED*** failed login with token=***MASKED***", sanitized)
    }

    @Test
    fun timberInitializer_initializesOnlyOnce() {
        TimberInitializer.init(enableLogging = true)
        TimberInitializer.init(enableLogging = true)
    }
}
