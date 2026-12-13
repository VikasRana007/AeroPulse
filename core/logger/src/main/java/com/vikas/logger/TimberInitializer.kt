package com.vikas.logger

import timber.log.Timber

object TimberInitializer {
    private var isInitialized = false

    fun init(enableLogging: Boolean) {
        if (!isInitialized && enableLogging) {
            Timber.plant(Timber.DebugTree())
            isInitialized = true
        }
    }
}
