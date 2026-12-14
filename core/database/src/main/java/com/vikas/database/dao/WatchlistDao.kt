package com.vikas.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikas.database.entity.WatchlistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(watchlist: WatchlistEntity)

    @Query("SELECT * FROM watchlist ORDER BY createdAtEpochMs DESC")
    fun getAllWatchlists(): Flow<List<WatchlistEntity>>

    @Query("DELETE FROM watchlist WHERE id = :id")
    suspend fun deleteWatchlistById(id: String)
}
