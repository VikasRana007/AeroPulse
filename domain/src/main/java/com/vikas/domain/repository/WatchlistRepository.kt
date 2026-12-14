package com.vikas.domain.repository

import com.vikas.domain.model.Watchlist
import kotlinx.coroutines.flow.Flow

interface WatchlistRepository {
    fun getWatchlistsStream(): Flow<List<Watchlist>>
    suspend fun insertWatchlist(watchlist: Watchlist): Result<Unit>
    suspend fun deleteWatchlist(watchlistId: String): Result<Unit>
}
