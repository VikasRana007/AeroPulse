package com.vikas.database.di

import android.content.Context
import androidx.room.Room
import com.vikas.database.AeroPulseDatabase
import com.vikas.database.dao.ArticleDao
import com.vikas.database.dao.RemoteKeysDao
import com.vikas.database.dao.WatchlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AeroPulseDatabase {
        return Room.databaseBuilder(
            context,
            AeroPulseDatabase::class.java,
            "aeropulse.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideArticleDao(database: AeroPulseDatabase): ArticleDao = database.articleDao()

    @Provides
    fun provideRemoteKeysDao(database: AeroPulseDatabase): RemoteKeysDao = database.remoteKeysDao()

    @Provides
    fun provideWatchlistDao(database: AeroPulseDatabase): WatchlistDao = database.watchlistDao()
}
