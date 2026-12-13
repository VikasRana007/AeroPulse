package com.vikas.logger

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductionLogger @Inject constructor() : AppLogger {

    override fun d(tag: String, message: String, throwable: Throwable?) {
        // Debug logs are no-ops in release to save CPU and battery
    }

    override fun i(tag: String, message: String, throwable: Throwable?) {
        // Info logs are no-ops in release
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        val sanitizedMsg = sanitizeMessage(message)
        val breadcrumb = "WARN [$tag]: $sanitizedMsg"

        // 1. Record Crashlytics Breadcrumb
        // FirebaseCrashlytics.getInstance().log(breadcrumb)

        // 2. Record Non-Fatal Warning Exception
        // throwable?.let { FirebaseCrashlytics.getInstance().recordException(it) }
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        val sanitizedMsg = sanitizeMessage(message)
        val breadcrumb = "ERROR [$tag]: $sanitizedMsg"

        // 1. Record Crashlytics Breadcrumb
        // FirebaseCrashlytics.getInstance().log(breadcrumb)

        // 2. Record Error / Non-Fatal Exception in Firebase Console
        // val errorToRecord = throwable ?: Exception("ERROR [$tag]: $sanitizedMsg")
        // FirebaseCrashlytics.getInstance().recordException(errorToRecord)
    }

    /**
     * Best Practice: Automatic PII & Sensitive Data Sanitizer
     * Strips authorization tokens, email addresses, and passwords from log strings.
     */
    fun sanitizeMessage(rawMessage: String): String {
        var cleanMessage = rawMessage

        // Mask Bearer Tokens / API Keys
        cleanMessage = cleanMessage.replace(
            Regex("(?i)(bearer|token|apikey|password)\\s*[:=]\\s*[\"']?[^\"'\\s]+[\"']?"),
            "$1=***MASKED***"
        )

        // Mask Email Addresses
        cleanMessage = cleanMessage.replace(
            Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}"),
            "***EMAIL_MASKED***"
        )

        return cleanMessage
    }
}
