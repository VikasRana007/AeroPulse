package com.vikas.testing

import com.vikas.logger.AppLogger

class FakeAppLogger : AppLogger {
    val loggedMessages = mutableListOf<String>()

    override fun d(tag: String, message: String, throwable: Throwable?) {
        loggedMessages.add("D/[$tag]: $message")
    }

    override fun i(tag: String, message: String, throwable: Throwable?) {
        loggedMessages.add("I/[$tag]: $message")
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        loggedMessages.add("W/[$tag]: $message")
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        loggedMessages.add("E/[$tag]: $message${throwable?.let { " - ${it.message}" } ?: ""}")
    }
}
