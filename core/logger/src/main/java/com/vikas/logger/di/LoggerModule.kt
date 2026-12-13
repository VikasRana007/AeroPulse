package com.vikas.logger.di

import com.vikas.logger.AppLogger
import com.vikas.logger.BuildConfig
import com.vikas.logger.ProductionLogger
import com.vikas.logger.TimberInitializer
import com.vikas.logger.TimberLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LoggerModule {

    @Provides
    @Singleton
    fun provideAppLogger(
        timberLogger: TimberLogger,
        productionLogger: ProductionLogger
    ): AppLogger {
        return if (BuildConfig.ENABLE_LOGGING) {
            TimberInitializer.init(enableLogging = true)
            timberLogger
        } else {
            productionLogger
        }
    }
}
