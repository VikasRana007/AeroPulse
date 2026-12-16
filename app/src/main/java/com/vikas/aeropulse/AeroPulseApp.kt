package com.vikas.aeropulse

import android.app.Application
import com.vikas.logger.TimberInitializer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AeroPulseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.ENABLE_LOGGING) {
            TimberInitializer.init(enableLogging = true)
        }
    }
}
