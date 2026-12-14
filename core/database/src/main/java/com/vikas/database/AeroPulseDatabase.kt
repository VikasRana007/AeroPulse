package com.vikas.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vikas.database.dao.ArticleDao
import com.vikas.database.dao.RemoteKeysDao
import com.vikas.database.dao.WatchlistDao
import com.vikas.database.entity.ArticleEntity
import com.vikas.database.entity.ArticleRemoteKeysEntity
import com.vikas.database.entity.WatchlistEntity

@Database(
    entities = [
        ArticleEntity::class,
        ArticleRemoteKeysEntity::class,
        WatchlistEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AeroPulseDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun remoteKeysDao(): RemoteKeysDao
    abstract fun watchlistDao(): WatchlistDao
}
